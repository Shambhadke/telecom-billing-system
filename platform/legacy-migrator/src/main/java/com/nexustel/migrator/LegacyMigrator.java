package com.nexustel.migrator;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * One-shot copy of a MongoDB collection into the service-owned PostgreSQL schema.
 * Usage: java -jar legacy-migrator.jar [users|customers|plans|subscriptions|usages|invoices|payments|notifications|all]
 */
public class LegacyMigrator {
    public static void main(String[] args) throws Exception {
        String which = args.length == 0 ? "all" : args[0];
        String mongoUri = env("MONGODB_URI", "mongodb://127.0.0.1:27017/telecom_billing");
        String jdbc = env("DB_URL", "jdbc:postgresql://localhost:5432/telecom_billing");
        String user = env("DB_USER", "tbs");
        String password = env("DB_PASSWORD", "tbs");
        try (MongoClient mongo = MongoClients.create(mongoUri); Connection pg = DriverManager.getConnection(jdbc, user, password)) {
            MongoDatabase db = mongo.getDatabase(databaseName(mongoUri));
            List<String> names = "all".equals(which)
                    ? List.of("users", "customers", "plans", "subscriptions", "usages", "invoices", "payments", "notifications")
                    : List.of(which);
            for (String name : names) {
                int count = switch (name) {
                    case "users" -> users(db, pg);
                    case "customers" -> customers(db, pg);
                    case "plans" -> plans(db, pg);
                    case "subscriptions" -> subscriptions(db, pg);
                    case "usages" -> usage(db, pg);
                    case "invoices" -> invoices(db, pg);
                    case "payments" -> payments(db, pg);
                    case "notifications" -> notifications(db, pg);
                    default -> throw new IllegalArgumentException("Unknown collection " + name);
                };
                System.out.println("Migrated " + count + " " + name);
            }
        }
    }

    private static int users(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into identity.users (id, name, email, password_hash, role, status, created_at, updated_at) values (?,?,?,?,?,?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("users"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, doc.getString("name"));
            ps.setString(3, doc.getString("email"));
            ps.setString(4, doc.getString("passwordHash"));
            ps.setString(5, doc.getString("role"));
            ps.setString(6, doc.getString("status"));
            stamp(ps, 7, doc.getDate("createdAt"));
            stamp(ps, 8, doc.getDate("updatedAt"));
        });
    }

    private static int customers(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into customer.customers (id, user_id, customer_code, phone, address, account_status, created_at, updated_at) values (?,?,?,?,cast(? as jsonb),?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("customers"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, ref(doc, "userId"));
            ps.setString(3, doc.getString("customerCode"));
            ps.setString(4, doc.getString("phone"));
            ps.setString(5, json(doc.get("address")));
            ps.setString(6, doc.getString("accountStatus"));
            stamp(ps, 7, doc.getDate("createdAt"));
            stamp(ps, 8, doc.getDate("updatedAt"));
        });
    }

    private static int plans(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into catalog.plans (id, name, plan_code, monthly_price, included_data, included_sms, call_policy, data_overage_rate, sms_overage_rate, speed, description, status, created_at, updated_at) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("plans"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, doc.getString("name"));
            ps.setString(3, doc.getString("planCode"));
            ps.setDouble(4, num(doc, "monthlyPrice"));
            ps.setDouble(5, num(doc, "includedData"));
            ps.setDouble(6, num(doc, "includedSms"));
            ps.setString(7, doc.getString("callPolicy"));
            ps.setDouble(8, num(doc, "dataOverageRate"));
            ps.setDouble(9, num(doc, "smsOverageRate"));
            ps.setString(10, doc.getString("speed"));
            ps.setString(11, doc.getString("description"));
            ps.setString(12, doc.getString("status"));
            stamp(ps, 13, doc.getDate("createdAt"));
            stamp(ps, 14, doc.getDate("updatedAt"));
        });
    }

    private static int subscriptions(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into catalog.subscriptions (id, customer_id, plan_id, start_date, end_date, status, billing_cycle_day, created_at, updated_at) values (?,?,?,?,?,?,?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("subscriptions"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, ref(doc, "customerId"));
            ps.setString(3, ref(doc, "planId"));
            stamp(ps, 4, doc.getDate("startDate"));
            stamp(ps, 5, doc.getDate("endDate"));
            ps.setString(6, doc.getString("status"));
            ps.setInt(7, doc.getInteger("billingCycleDay", 1));
            stamp(ps, 8, doc.getDate("createdAt"));
            stamp(ps, 9, doc.getDate("updatedAt"));
        });
    }

    private static int usage(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into usage.usage_records (id, customer_id, type, quantity, unit, usage_date, charge, billing_period, is_billed, created_at, updated_at) values (?,?,?,?,?,?,?,?,?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("usages"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, ref(doc, "customerId"));
            ps.setString(3, doc.getString("type"));
            ps.setDouble(4, num(doc, "quantity"));
            ps.setString(5, doc.getString("unit"));
            stamp(ps, 6, doc.getDate("usageDate"));
            ps.setDouble(7, num(doc, "charge"));
            ps.setString(8, doc.getString("billingPeriod"));
            ps.setBoolean(9, Boolean.TRUE.equals(doc.getBoolean("isBilled")));
            stamp(ps, 10, doc.getDate("createdAt"));
            stamp(ps, 11, doc.getDate("updatedAt"));
        });
    }

    private static int invoices(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into billing.invoices (id, invoice_number, customer_id, billing_period, base_amount, usage_amount, data_charge, sms_charge, discount, tax, total_amount, status, due_date, generated_date, details, created_at, updated_at) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,cast(? as jsonb),?,?) on conflict (id) do nothing";
        return copy(db.getCollection("invoices"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, doc.getString("invoiceNumber"));
            ps.setString(3, ref(doc, "customerId"));
            ps.setString(4, doc.getString("billingPeriod"));
            ps.setDouble(5, num(doc, "baseAmount"));
            ps.setDouble(6, num(doc, "usageAmount"));
            ps.setDouble(7, num(doc, "dataCharge"));
            ps.setDouble(8, num(doc, "smsCharge"));
            ps.setDouble(9, num(doc, "discount"));
            ps.setDouble(10, num(doc, "tax"));
            ps.setDouble(11, num(doc, "totalAmount"));
            ps.setString(12, doc.getString("status"));
            stamp(ps, 13, doc.getDate("dueDate"));
            stamp(ps, 14, doc.getDate("generatedDate"));
            ps.setString(15, json(doc.get("details")));
            stamp(ps, 16, doc.getDate("createdAt"));
            stamp(ps, 17, doc.getDate("updatedAt"));
        });
    }

    private static int payments(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into payment.payments (id, invoice_id, customer_id, amount, transaction_id, idempotency_key, payment_method, status, gateway_response, paid_at, created_at, updated_at) values (?,?,?,?,?,?,?,?,cast(? as jsonb),?,?,?) on conflict (id) do nothing";
        return copy(db.getCollection("payments"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, ref(doc, "invoiceId"));
            ps.setString(3, ref(doc, "customerId"));
            ps.setDouble(4, num(doc, "amount"));
            ps.setString(5, doc.getString("transactionId"));
            ps.setString(6, doc.getString("idempotencyKey"));
            ps.setString(7, doc.getString("paymentMethod"));
            ps.setString(8, doc.getString("status"));
            ps.setString(9, json(doc.get("gatewayResponse")));
            stamp(ps, 10, doc.getDate("paidAt"));
            stamp(ps, 11, doc.getDate("createdAt"));
            stamp(ps, 12, doc.getDate("updatedAt"));
        });
    }

    private static int notifications(MongoDatabase db, Connection pg) throws Exception {
        String sql = "insert into notification.notifications (id, customer_id, user_id, type, title, message, channel, read, metadata, created_at, updated_at) values (?,?,?,?,?,?,?,?,cast(? as jsonb),?,?) on conflict (id) do nothing";
        return copy(db.getCollection("notifications"), pg, sql, (doc, ps) -> {
            ps.setString(1, id(doc));
            ps.setString(2, ref(doc, "customerId"));
            ps.setString(3, ref(doc, "userId"));
            ps.setString(4, doc.getString("type"));
            ps.setString(5, doc.getString("title"));
            ps.setString(6, doc.getString("message"));
            ps.setString(7, doc.getString("channel"));
            ps.setBoolean(8, Boolean.TRUE.equals(doc.getBoolean("read")));
            ps.setString(9, json(doc.get("metadata")));
            stamp(ps, 10, doc.getDate("createdAt"));
            stamp(ps, 11, doc.getDate("updatedAt"));
        });
    }

    private interface Binder {
        void bind(Document doc, PreparedStatement ps) throws Exception;
    }

    private static int copy(MongoCollection<Document> collection, Connection pg, String sql, Binder binder) throws Exception {
        int count = 0;
        try (PreparedStatement ps = pg.prepareStatement(sql)) {
            for (Document doc : collection.find()) {
                binder.bind(doc, ps);
                ps.executeUpdate();
                count++;
            }
        }
        return count;
    }

    private static String id(Document doc) {
        Object raw = doc.get("_id");
        if (raw instanceof ObjectId objectId) {
            return objectId.toHexString();
        }
        return String.valueOf(raw);
    }

    private static String ref(Document doc, String field) {
        Object raw = doc.get(field);
        if (raw instanceof ObjectId objectId) {
            return objectId.toHexString();
        }
        return raw == null ? null : String.valueOf(raw);
    }

    private static double num(Document doc, String field) {
        Object raw = doc.get(field);
        return raw instanceof Number number ? number.doubleValue() : 0;
    }

    private static String json(Object value) {
        if (value == null) {
            return "{}";
        }
        if (value instanceof Document document) {
            return document.toJson();
        }
        return String.valueOf(value);
    }

    private static void stamp(PreparedStatement ps, int index, Date date) throws Exception {
        ps.setTimestamp(index, Timestamp.from(date == null ? Instant.now() : date.toInstant()));
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String databaseName(String uri) {
        int slash = uri.lastIndexOf('/');
        if (slash < 0) {
            return "telecom_billing";
        }
        String name = uri.substring(slash + 1);
        int query = name.indexOf('?');
        return query < 0 ? name : name.substring(0, query);
    }
}
