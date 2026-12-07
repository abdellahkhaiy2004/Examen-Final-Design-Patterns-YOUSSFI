package ma.enset.expedition.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * Aspect de journalisation : pour chaque appel d'une methode du modele applicatif,
 * consigne le nom de la methode et l'issue de l'appel (succes ou exception).
 */
@Aspect
public class JournalisationAspect {

    /** Toutes les methodes des classes du modele applicatif (quelle que soit leur visibilite). */
    @Pointcut("execution(* ma.enset.expedition.model..*.*(..))")
    public void methodesDuModele() {
    }

    @Around("methodesDuModele()")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        String methode = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
        try {
            Object resultat = joinPoint.proceed();
            Journal.ajouter("[JOURNAL] " + methode + " : succès");
            return resultat;
        } catch (Throwable exception) {
            Journal.ajouter("[JOURNAL] " + methode + " : exception " + exception.getClass().getSimpleName()
                    + " (" + exception.getMessage() + ")");
            throw exception;
        }
    }
}
