import java.util.Objects;

public class Main {

    sealed interface PaymentEvent permits Authorized, Captured, Refunded, Chargeback { }
    record Authorized(String id, long amount) implements PaymentEvent { }
    record Captured(String id, long amount) implements PaymentEvent { }
    record Refunded(String id, long amount) implements PaymentEvent { }
    record Chargeback(String id, long amount) implements PaymentEvent { }

    public static void main(String... args) {
        expect(null, handleEventSwitch(null));
        expect("authorizedOK(id=1,amount=100)", handleEventSwitch(new Authorized("1", 100)));
        expect("authorizedRejected(id=1,amount=1001)", handleEventSwitch(new Authorized("1", 1001)));
        expect("capturedOK(id=2,amount=200)", handleEventSwitch(new Captured("2", 200)));
        expect("refundedOK(id=3,amount=300)", handleEventSwitch(new Refunded("3", 300)));
        expect("chargebackOK(id=4,amount=400)", handleEventSwitch(new Chargeback("4", 400)));

        expect(null, handleEventSwitch(null));
        expect("authorizedOK(id=5,amount=500)", handleEventInstanceOf(new Authorized("5", 500)));
        expect("capturedOK(id=6,amount=600)", handleEventInstanceOf(new Captured("6", 600)));
        expect("refundedOK(id=7,amount=700)", handleEventInstanceOf(new Refunded("7", 700)));
        expect(null, handleEventInstanceOf(new Chargeback("8", 800))); // молча игнорирует новый тип

        System.out.println("done");
    }

    static String handleEventSwitch(PaymentEvent event) {
        return switch(event) {
            case null -> null;
            case Authorized(String id, long amount) when amount > 1000 ->
                "authorizedRejected(id=%s,amount=%d)".formatted(id, amount);
            case Authorized(String id, long amount) ->
                "authorizedOK(id=%s,amount=%d)".formatted(id, amount);
            case Captured(String id, long amount) ->
                "capturedOK(id=%s,amount=%d)".formatted(id, amount);
            case Refunded(String id, long amount) ->
                "refundedOK(id=%s,amount=%d)".formatted(id, amount);
            case Chargeback(String id, long amount) ->
                "chargebackOK(id=%s,amount=%d)".formatted(id, amount);
        };
    }

    static String handleEventInstanceOf(PaymentEvent event) {
        if (event instanceof Authorized e) {
            return "authorizedOK(id=%s,amount=%d)".formatted(e.id(), e.amount());
        } else if (event instanceof Captured e) {
            return "capturedOK(id=%s,amount=%d)".formatted(e.id(), e.amount());
        } else if (event instanceof Refunded e) {
            return "refundedOK(id=%s,amount=%d)".formatted(e.id(), e.amount());
        } else {
            return null;
        }
    }

    static void expect(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected '%s', got '%s'".formatted(expected, actual));
        }
    }
}
