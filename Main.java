import java.util.*;

public class Main {

    public static void main(String[] args) {

        System.out.println("===== DECORATOR: REPORT SYSTEM =====");

        IReport report = new SalesReport();

        report = new DateFilterDecorator(report, "2025-01-01", "2025-12-31");
        report = new SortingDecorator(report, "amount");
        report = new CsvExportDecorator(report);

        System.out.println(report.generate());


        System.out.println("\n===== ADAPTER: DELIVERY SYSTEM =====");

        IInternalDeliveryService delivery1 =
                DeliveryServiceFactory.getService("internal");
        delivery1.deliverOrder("1001");
        System.out.println(delivery1.getDeliveryStatus("1001"));


        IInternalDeliveryService delivery2 =
                DeliveryServiceFactory.getService("externalA");
        delivery2.deliverOrder("2002");
        System.out.println(delivery2.getDeliveryStatus("2002"));


        IInternalDeliveryService delivery3 =
                DeliveryServiceFactory.getService("externalB");
        delivery3.deliverOrder("3003");
        System.out.println(delivery3.getDeliveryStatus("3003"));
    }
}

//////////////////// DECORATOR PATTERN ////////////////////

interface IReport {
    String generate();
}


class SalesReport implements IReport {
    public String generate() {
        return "Sales Report:\nOrder1 - $100\nOrder2 - $250\nOrder3 - $90";
    }
}


class UserReport implements IReport {
    public String generate() {
        return "User Report:\nUser1\nUser2\nUser3";
    }
}


abstract class ReportDecorator implements IReport {

    protected IReport report;

    public ReportDecorator(IReport report) {
        this.report = report;
    }
    public String generate() {
        return report.generate();
    }
}


class DateFilterDecorator extends ReportDecorator {

    private String startDate;
    private String endDate;

    public DateFilterDecorator(IReport report, String startDate, String endDate) {
        super(report);
        this.startDate = startDate;
        this.endDate = endDate;
    }
    public String generate() {
        return report.generate()
                + "\n[Filtered by date: " + startDate + " - " + endDate + "]";
    }
}


class SortingDecorator extends ReportDecorator {
    private String criteria;
    public SortingDecorator(IReport report, String criteria) {
        super(report);
        this.criteria = criteria;
    }
    public String generate() {
        return report.generate()
                + "\n[Sorted by: " + criteria + "]";
    }
}


class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }
    public String generate() {
        return report.generate() + "\n[Exported to CSV]";
    }
}


class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }
    public String generate() {
        return report.generate() + "\n[Exported to PDF]";
    }
}


class AmountFilterDecorator extends ReportDecorator {
    private double minAmount;
    public AmountFilterDecorator(IReport report, double minAmount) {
        super(report);
        this.minAmount = minAmount;
    }
    public String generate() {
        return report.generate()
                + "\n[Filtered by amount > " + minAmount + "]";
    }
}

//////////////////// ADAPTER PATTERN ////////////////////

interface IInternalDeliveryService {

    void deliverOrder(String orderId);

    String getDeliveryStatus(String orderId);

    double calculateCost(String orderId);
}


class InternalDeliveryService implements IInternalDeliveryService {
    public void deliverOrder(String orderId) {
        System.out.println("Internal delivery started for order " + orderId);
    }
    public String getDeliveryStatus(String orderId) {
        return "Internal delivery in progress";
    }
    public double calculateCost(String orderId) {
        return 10.0;
    }
}


//////////////////// External Service A ////////////////////

class ExternalLogisticsServiceA {
    public void shipItem(int itemId) {
        System.out.println("ServiceA shipping item " + itemId);
    }
    public String trackShipment(int shipmentId) {
        return "ServiceA shipment is on the way";
    }
}


class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA serviceA =
            new ExternalLogisticsServiceA();
    public void deliverOrder(String orderId) {
        try {
            int id = Integer.parseInt(orderId);
            serviceA.shipItem(id);
        } catch (Exception e) {
            System.out.println("Error in AdapterA: " + e.getMessage());
        }
    }

    public String getDeliveryStatus(String orderId) {
        try {
            int id = Integer.parseInt(orderId);
            return serviceA.trackShipment(id);
        } catch (Exception e) {
            return "Error retrieving status";
        }
    }
    public double calculateCost(String orderId) {
        return 15.0;
    }
}

//////////////////// External Service B ////////////////////

class ExternalLogisticsServiceB {

    public void sendPackage(String packageInfo) {
        System.out.println("ServiceB sending package " + packageInfo);
    }
    public String checkPackageStatus(String trackingCode) {
        return "ServiceB package delivered";
    }
}


class LogisticsAdapterB implements IInternalDeliveryService {

    private ExternalLogisticsServiceB serviceB =
            new ExternalLogisticsServiceB();
    public void deliverOrder(String orderId) {
        try {
            serviceB.sendPackage(orderId);
        } catch (Exception e) {
            System.out.println("Error in AdapterB: " + e.getMessage());
        }
    }

    public String getDeliveryStatus(String orderId) {
        try {
            return serviceB.checkPackageStatus(orderId);
        } catch (Exception e) {
            return "Error retrieving status";
        }
    }
    public double calculateCost(String orderId) {
        return 20.0;
    }
}

//////////////////// FACTORY ////////////////////

class DeliveryServiceFactory {

    public static IInternalDeliveryService getService(String type) {

        if (type.equalsIgnoreCase("internal"))
            return new InternalDeliveryService();

        if (type.equalsIgnoreCase("externalA"))
            return new LogisticsAdapterA();

        if (type.equalsIgnoreCase("externalB"))
            return new LogisticsAdapterB();

        throw new IllegalArgumentException("Unknown delivery type");
    }
}