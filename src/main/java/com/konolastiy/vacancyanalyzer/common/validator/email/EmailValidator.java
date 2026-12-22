package com.konolastiy.vacancyanalyzer.common.validator.email;

import com.konolastiy.vacancyanalyzer.common.ApplicationConstants;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import org.springframework.lang.NonNull;

public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

  @Override
  public boolean isValid(String email, @NonNull ConstraintValidatorContext context) {
    // Absent values are reported by @NotBlank; a validator must not throw on null.
    return email == null || validateEmail(email);
  }

  private boolean validateEmail(@NonNull final String email) {
    final Matcher matcher = ApplicationConstants.Validation.EMAIL_PATTERN.matcher(email);
    return matcher.matches();
  }
}
