package model.rules;

import java.util.Optional;

public interface EnrollmentRule {
    Optional<String> validate(RuleContext ctx);
}
