package org.example;

// FACTORY METHOD PATTERN
// The admin screen only knows "a ResourceFactory". Each subclass decides
// which kind of Resource is created.
abstract class ResourceFactory {

    // the factory method
    abstract Resource createResource(String name, int capacity, String owner);

    // common steps shared by all factories
    public Resource create(String name, int capacity, String owner, boolean accessible, String features) {
        Resource resource = createResource(name, capacity, owner);
        resource.setAccessible(accessible);
        resource.setFeatures(features);
        return resource;
    }

    // used by the GUI combo box
    public static ResourceFactory forType(String type) {
        if (type.equals("Study Room")) {
            return new StudyRoomFactory();
        } else if (type.equals("Laboratory")) {
            return new LaboratoryFactory();
        } else if (type.equals("Meeting Room")) {
            return new MeetingRoomFactory();
        } else if (type.equals("Equipment")) {
            return new EquipmentFactory();
        }
        throw new IllegalArgumentException("Unknown resource type: " + type);
    }
}

class StudyRoomFactory extends ResourceFactory {
    @Override
    Resource createResource(String name, int capacity, String owner) {
        return new StudyRoom(name, capacity, owner);
    }
}

class LaboratoryFactory extends ResourceFactory {
    @Override
    Resource createResource(String name, int capacity, String owner) {
        return new Laboratory(name, capacity, owner);
    }
}

class MeetingRoomFactory extends ResourceFactory {
    @Override
    Resource createResource(String name, int capacity, String owner) {
        return new MeetingRoom(name, capacity, owner);
    }
}

class EquipmentFactory extends ResourceFactory {
    @Override
    Resource createResource(String name, int capacity, String owner) {
        return new Equipment(name, capacity, owner);
    }
}
