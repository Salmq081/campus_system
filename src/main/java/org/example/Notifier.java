package org.example;

// DECORATOR PATTERN
// Every notification goes to the in-app inbox. Email and SMS are
// wrapped around it only for users who switched them on.
interface Notifier {
    void send(User user, String message);
}

class InAppNotifier implements Notifier {
    @Override
    public void send(User user, String message) {
        user.addNotification(message);
    }
}

abstract class NotifierDecorator implements Notifier {
    private Notifier wrapped;

    public NotifierDecorator(Notifier wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void send(User user, String message) {
        wrapped.send(user, message);
    }
}

class EmailDecorator extends NotifierDecorator {
    public EmailDecorator(Notifier wrapped) {
        super(wrapped);
    }

    @Override
    public void send(User user, String message) {
        super.send(user, message);
        System.out.println("[EMAIL to " + user.getUsername() + "@campus.edu] " + message);
        if (!user.getNotifications().isEmpty()) {
            user.getNotifications().set(0, user.getNotifications().get(0) + " [Email]");
        }
    }
}

class SmsDecorator extends NotifierDecorator {
    public SmsDecorator(Notifier wrapped) {
        super(wrapped);
    }

    @Override
    public void send(User user, String message) {
        super.send(user, message);
        System.out.println("[SMS to " + user.getName() + "] " + message);
        if (!user.getNotifications().isEmpty()) {
            user.getNotifications().set(0, user.getNotifications().get(0) + " [SMS]");
        }
    }
}

// Builds the right chain for a user and sends the message
class Notifications {
    public static void send(User user, String message) {
        Notifier notifier = new InAppNotifier();
        if (user.isEmailOn()) {
            notifier = new EmailDecorator(notifier);
        }
        if (user.isSmsOn()) {
            notifier = new SmsDecorator(notifier);
        }
        notifier.send(user, message);
    }
}
