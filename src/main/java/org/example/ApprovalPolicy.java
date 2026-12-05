package org.example;

import java.util.ArrayList;
import java.util.List;

// STRATEGY PATTERN
// Every resource has an approval policy. The policy decides which checks
// a booking must pass before it becomes confirmed.
interface ApprovalPolicy {
    String getName();

    List<String> getRequiredChecks();
}

// Booked immediately (no checks)
class AutoApproval implements ApprovalPolicy {
    @Override
    public String getName() {
        return "Immediate";
    }

    @Override
    public List<String> getRequiredChecks() {
        return new ArrayList<>();
    }
}

// One check by an administrator
class AdminApproval implements ApprovalPolicy {
    @Override
    public String getName() {
        return "Admin approval";
    }

    @Override
    public List<String> getRequiredChecks() {
        List<String> checks = new ArrayList<>();
        checks.add("Admin approval");
        return checks;
    }
}

// Lab requests: safety review first, then the administrator
class SafetyReviewApproval implements ApprovalPolicy {
    @Override
    public String getName() {
        return "Safety review + Admin";
    }

    @Override
    public List<String> getRequiredChecks() {
        List<String> checks = new ArrayList<>();
        checks.add("Safety review");
        checks.add("Admin approval");
        return checks;
    }
}
