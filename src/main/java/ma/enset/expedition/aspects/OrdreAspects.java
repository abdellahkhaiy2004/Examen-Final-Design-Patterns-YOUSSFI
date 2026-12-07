package ma.enset.expedition.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

/**
 * Ordre d'application des aspects : la journalisation enveloppe le controle d'acces,
 * donc un appel refuse par la securite est journalise comme une exception.
 */
@Aspect
@DeclarePrecedence("JournalisationAspect, SecuriteAspect")
public class OrdreAspects {
}
