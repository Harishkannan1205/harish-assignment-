import java.util.*;

// ---------------- Order Class ----------------
class Order {
    private String orderId;
    private String buyer;
    private List<String> items;
    private double totalAmount;
    private Date purchaseDate;

    public Order(String orderId, String buyer, List<String> items, double totalAmount, Date purchaseDate) {
        this.orderId = orderId;
        this.buyer = buyer;
        this.items = items;
        this.totalAmount = totalAmount;
        this.purchaseDate = purchaseDate;
    }

    public String getOrderId() { return orderId; }
    public String getBuyer() { return buyer; }
    public List<String> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public Date getPurchaseDate() { return purchaseDate; }

    @Override
    public String toString() {
        return "Order{" + "orderId='" + orderId + '\'' + ", buyer='" + buyer + '\'' +
                ", items=" + items + ", totalAmount=" + totalAmount + ", purchaseDate=" + purchaseDate + '}';
    }
}

// ---------------- ReturnRequest Class ----------------
class ReturnRequest {
    private String rmaId;
    private String orderId;
    private String reason;
    private String condition;
    private String status;

    public ReturnRequest(String rmaId, String orderId, String reason, String condition) {
        this.rmaId = rmaId;
        this.orderId = orderId;
        this.reason = reason;
        this.condition = condition;
        this.status = "REQUESTED";
    }

    public String getRmaId() { return rmaId; }
    public String getOrderId() { return orderId; }
    public String getReason() { return reason; }
    public String getCondition() { return condition; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "ReturnRequest{" + "rmaId='" + rmaId + '\'' + ", orderId='" + orderId + '\'' +
                ", reason='" + reason + '\'' + ", condition='" + condition + '\'' + ", status='" + status + '\'' + '}';
    }
}

// ---------------- Refund Base Class ----------------
class Refund {
    protected String refundId;
    protected String rmaId;
    protected String method;
    protected double amount;
    protected Date processedDate;

    public Refund(String refundId, String rmaId, String method, double amount) {
        this.refundId = refundId;
        this.rmaId = rmaId;
        this.method = method;
        this.amount = amount;
        this.processedDate = new Date();
    }

    public void processRefund() {
        System.out.println("Processing generic refund of " + amount + " via " + method);
    }

    @Override
    public String toString() {
        return "Refund{" + "refundId='" + refundId + '\'' + ", rmaId='" + rmaId + '\'' +
                ", method='" + method + '\'' + ", amount=" + amount + ", processedDate=" + processedDate + '}';
    }
}

// ---------------- Inheritance ----------------
class CardRefund extends Refund {
    public CardRefund(String refundId, String rmaId, double amount) {
        super(refundId, rmaId, "Card", amount);
    }

    @Override
    public void processRefund() {
        System.out.println("Processing Card Refund of " + amount + " to customer’s card.");
    }
}

class WalletRefund extends Refund {
    public WalletRefund(String refundId, String rmaId, double amount) {
        super(refundId, rmaId, "Wallet", amount);
    }

    @Override
    public void processRefund() {
        System.out.println("Processing Wallet Refund of " + amount + " to customer’s wallet.");
    }
}

// ---------------- RMAService Class ----------------
class RMAService {
    private Map<String, ReturnRequest> requests = new HashMap<>();
    private List<Refund> refunds = new ArrayList<>();

    public ReturnRequest createRMA(String rmaId, String orderId, String reason, String condition) {
        ReturnRequest req = new ReturnRequest(rmaId, orderId, reason, condition);
        requests.put(rmaId, req);
        System.out.println("Created RMA: " + req);
        return req;
    }

    public ReturnRequest createRMA(String rmaId, String orderId, String reason, String condition, String photos) {
        ReturnRequest req = new ReturnRequest(rmaId, orderId, reason + " [Photos Attached: " + photos + "]", condition);
        requests.put(rmaId, req);
        System.out.println("Created RMA with Photos: " + req);
        return req;
    }

    public void inspectItem(String rmaId) {
        ReturnRequest req = requests.get(rmaId);
        if (req != null) {
            System.out.println("Inspecting item for RMA " + rmaId + ": Condition = " + req.getCondition());
        }
    }

    public void approve(String rmaId) {
        ReturnRequest req = requests.get(rmaId);
        if (req != null) {
            req.setStatus("APPROVED");
            System.out.println("Approved RMA: " + rmaId);
        }
    }

    public void deny(String rmaId) {
        ReturnRequest req = requests.get(rmaId);
        if (req != null) {
            req.setStatus("DENIED");
            System.out.println("Denied RMA: " + rmaId);
        }
    }

    public void processRefund(Refund refund) {
        refund.processRefund();
        refunds.add(refund);
    }

    public void printSummary() {
        System.out.println("\n--- Daily RMA Summary ---");
        for (ReturnRequest req : requests.values()) {
            System.out.println(req);
        }
        System.out.println("\n--- Refund Summary ---");
        for (Refund r : refunds) {
            System.out.println(r);
        }
    }
}

// ---------------- Main Class ----------------
public class RMAAppMain {
    public static void main(String[] args) {
        RMAService service = new RMAService();

        Order order1 = new Order("O101", "Harish", Arrays.asList("Shoes", "Watch"), 2500, new Date());

        ReturnRequest req1 = service.createRMA("RMA1001", order1.getOrderId(), "Size issue", "Good");
        service.inspectItem("RMA1001");
        service.approve("RMA1001");

        Refund refund1 = new CardRefund("REF1001", req1.getRmaId(), order1.getTotalAmount());
        service.processRefund(refund1);

        Refund refund2 = new WalletRefund("REF1002", req1.getRmaId(), 500);
        service.processRefund(refund2);

        service.printSummary();
    }
}
