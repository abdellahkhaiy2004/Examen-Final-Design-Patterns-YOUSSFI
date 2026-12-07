package ma.enset.expedition.aspects;

import ma.enset.expedition.securite.AccesRefuseException;
import ma.enset.expedition.securite.RoleRequis;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * Aspect de controle d'acces sur les operations sensibles (@RoleRequis).
 * Le role est verifie AVANT l'execution : un appel refuse n'execute jamais la methode,
 * donc aucun changement d'etat n'est possible.
 */
@Aspect
public class SecuriteAspect {

    @Around("execution(* *(..)) && @annotation(roleRequis)")
    public Object verifierRole(ProceedingJoinPoint joinPoint, RoleRequis roleRequis) throws Throwable {
        Utilisateur utilisateur = SecurityContext.getUtilisateur();
        if (utilisateur == null || !utilisateur.aLeRole(roleRequis.value())) {
            throw new AccesRefuseException("Accès refusé à " + joinPoint.getSignature().getName() + "() : rôle "
                    + roleRequis.value() + " requis (utilisateur : " + (utilisateur == null ? "non connecté" : utilisateur) + ")");
        }
        return joinPoint.proceed();
    }
}
