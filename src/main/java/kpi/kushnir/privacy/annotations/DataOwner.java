package kpi.kushnir.privacy.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indicates an entity field that contains the pseudonym of the owner of personal data (Data Subject).
 * Used to select the correct DEK key during encryption and decryption.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataOwner {
}
