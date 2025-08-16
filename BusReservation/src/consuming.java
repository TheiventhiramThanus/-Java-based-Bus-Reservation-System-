// Abstract class
abstract class Vehicle {
    // Abstract method for starting the vehicle
    public abstract void start();

    // Abstract method for stopping the vehicle
    public abstract void stop();
}

// Concrete class: Car
class Car extends Vehicle {
    @Override
    public void start() {
        System.out.println("Car is starting.");
    }

    @Override
    public void stop() {
        System.out.println("Car is stopping.");
    }
}

// Concrete class: Bike
class Bike extends Vehicle {
    @Override
    public void start() {
        System.out.println("Bike is starting.");
    }

    @Override
    public void stop() {
        System.out.println("Bike is stopping.");
    }
}

// Class to test the Vehicle subclasses
class VehicleTest {
    public void performTest() {
        Vehicle car = new Car();
        Vehicle bike = new Bike();

        car.start();
        car.stop();

        bike.start();
        bike.stop();
    }
}
