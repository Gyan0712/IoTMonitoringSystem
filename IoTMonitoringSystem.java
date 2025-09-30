import java.util.*;
import java.time.*;

// Main Class
public class IoTMonitoringSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MonitoringService service = new MonitoringService();

        // Initialize some devices
        service.addDevice(new TemperatureSensor("TempSensor-1"));
        service.addDevice(new MotionSensor("MotionSensor-1"));

        System.out.println("=== Welcome to IoT Monitoring System ===");

        while (true) {
            System.out.println("\n1. View All Devices");
            System.out.println("2. Read Device Data");
            System.out.println("3. Generate Alerts");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");

            int choice = -1;
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    service.listDevices();
                    break;
                case 2:
                    System.out.print("Enter Device ID to read: ");
                    String id = scanner.nextLine();
                    try {
                        Reading reading = service.readDevice(id);
                        System.out.println(reading);
                    } catch (DeviceNotFoundException | DeviceOfflineException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 3:
                    List<Alert> alerts = service.generateAlerts();
                    if (alerts.isEmpty()) {
                        System.out.println("No alerts at the moment.");
                    } else {
                        System.out.println("--- Alerts ---");
                        for (Alert alert : alerts) {
                            System.out.println(alert);
                        }
                    }
                    break;
                case 4:
                    System.out.println("Exiting... Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Enter 1-4.");
            }
        }
    }

    // =================== MODELS ===================

    static abstract class Device {
        protected String deviceId;
        protected DeviceStatus status;
        protected List<Reading> readings;

        public Device(String deviceId) {
            this.deviceId = deviceId;
            this.status = DeviceStatus.ONLINE;
            this.readings = new ArrayList<>();
        }

        public String getDeviceId() {
            return deviceId;
        }

        public DeviceStatus getStatus() {
            return status;
        }

        public abstract Reading readData() throws SensorErrorException;

        @Override
        public String toString() {
            return "Device{" +
                    "ID='" + deviceId + '\'' +
                    ", Status=" + status +
                    '}';
        }
    }

    static class TemperatureSensor extends Device {
        public TemperatureSensor(String id) {
            super(id);
        }

        @Override
        public Reading readData() throws SensorErrorException {
            if (status == DeviceStatus.OFFLINE) {
                throw new SensorErrorException("Temperature sensor offline");
            }
            double temp = 20 + Math.random() * 15; // Random 20-35°C
            Reading r = new Reading(deviceId, "Temperature", temp);
            readings.add(r);
            return r;
        }
    }

    static class MotionSensor extends Device {
        public MotionSensor(String id) {
            super(id);
        }

        @Override
        public Reading readData() throws SensorErrorException {
            if (status == DeviceStatus.OFFLINE) {
                throw new SensorErrorException("Motion sensor offline");
            }
            boolean motionDetected = new Random().nextBoolean();
            Reading r = new Reading(deviceId, "Motion", motionDetected ? 1 : 0);
            readings.add(r);
            return r;
        }
    }

    static class Reading {
        private String deviceId;
        private String type;
        private Object value;
        private LocalDateTime timestamp;

        public Reading(String deviceId, String type, Object value) {
            this.deviceId = deviceId;
            this.type = type;
            this.value = value;
            this.timestamp = LocalDateTime.now();
        }

        @Override
        public String toString() {
            return "Reading{" +
                    "Device='" + deviceId + '\'' +
                    ", Type='" + type + '\'' +
                    ", Value=" + value +
                    ", Time=" + timestamp +
                    '}';
        }
    }

    static class Alert {
        private String deviceId;
        private String message;
        private LocalDateTime timestamp;

        public Alert(String deviceId, String message) {
            this.deviceId = deviceId;
            this.message = message;
            this.timestamp = LocalDateTime.now();
        }

        @Override
        public String toString() {
            return "Alert{" +
                    "Device='" + deviceId + '\'' +
                    ", Message='" + message + '\'' +
                    ", Time=" + timestamp +
                    '}';
        }
    }

    enum DeviceStatus {
        ONLINE, OFFLINE
    }

    // =================== EXCEPTIONS ===================

    static class DeviceNotFoundException extends Exception {
        public DeviceNotFoundException(String msg) {
            super(msg);
        }
    }

    static class DeviceOfflineException extends Exception {
        public DeviceOfflineException(String msg) {
            super(msg);
        }
    }

    static class SensorErrorException extends Exception {
        public SensorErrorException(String msg) {
            super(msg);
        }
    }

    // =================== SERVICE ===================

    static class MonitoringService {
        private List<Device> devices;

        public MonitoringService() {
            devices = new ArrayList<>();
        }

        public void addDevice(Device device) {
            devices.add(device);
        }

        public void listDevices() {
            if (devices.isEmpty()) {
                System.out.println("No devices registered.");
            } else {
                for (Device d : devices) {
                    System.out.println(d);
                }
            }
        }

        public Reading readDevice(String id) throws DeviceNotFoundException, DeviceOfflineException {
            for (Device d : devices) {
                if (d.getDeviceId().equals(id)) {
                    try {
                        return d.readData();
                    } catch (SensorErrorException e) {
                        throw new DeviceOfflineException(e.getMessage());
                    }
                }
            }
            throw new DeviceNotFoundException("Device ID " + id + " not found");
        }

        public List<Alert> generateAlerts() {
            List<Alert> alerts = new ArrayList<>();
            for (Device d : devices) {
                try {
                    Reading r = d.readData();
                    if (r.type.equals("Temperature") && (double) r.value > 30) {
                        alerts.add(new Alert(d.getDeviceId(), "High Temperature!"));
                    }
                    if (r.type.equals("Motion") && (int) r.value == 1) {
                        alerts.add(new Alert(d.getDeviceId(), "Motion Detected!"));
                    }
                } catch (SensorErrorException ignored) {}
            }
            return alerts;
        }
    }
}
