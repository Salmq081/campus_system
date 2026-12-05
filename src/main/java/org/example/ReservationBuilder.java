package org.example;

// BUILDER PATTERN
// A reservation has many parts. The builder sets them step by step
// and checks that nothing is missing before building.
class ReservationBuilder {
    private int id;
    private User user;
    private Resource resource;
    private TimeSlot slot;
    private String purpose = "";

    public ReservationBuilder setId(int id) {
        this.id = id;
        return this;
    }

    public ReservationBuilder setUser(User user) {
        this.user = user;
        return this;
    }

    public ReservationBuilder setResource(Resource resource) {
        this.resource = resource;
        return this;
    }

    public ReservationBuilder setSlot(TimeSlot slot) {
        this.slot = slot;
        return this;
    }

    public ReservationBuilder setPurpose(String purpose) {
        this.purpose = purpose;
        return this;
    }

    public Reservation build() {
        if (user == null || resource == null || slot == null) {
            throw new BookingException("A reservation needs a user, a resource and a time.");
        }
        return new Reservation(id, user, resource, slot, purpose);
    }
}
