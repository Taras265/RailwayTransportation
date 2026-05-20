package railwaytransportation.railwaytransportation;

public class RailwayTransportationException extends RuntimeException { // власний Exception
    public RailwayTransportationException(String message) {
        super(message);
    }

    public RailwayTransportationException(String message, Throwable cause) {
        super(message, cause);
    }
}