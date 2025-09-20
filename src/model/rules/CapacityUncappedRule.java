package model.rules;

import java.util.Optional;

public class CapacityUncappedRule implements EnrollmentRule {
    @Override public Optional<String> validate(RuleContext ctx) {
        return Optional.empty();
    }
}
