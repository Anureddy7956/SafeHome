package com.safehome.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation (Advanced Java concept: Annotations + Reflection).
 * Every important class of SafeHome is tagged with this annotation.
 * The "About" page reads these values at runtime using reflection.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ModuleInfo {
    String name();
    String description() default "";
    String concept() default "Servlet";
    String author() default "SafeHome Team";
}
