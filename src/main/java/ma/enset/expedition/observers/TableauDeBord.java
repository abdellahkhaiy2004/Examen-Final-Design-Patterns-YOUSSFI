package ma.enset.expedition.observers;

import ma.enset.expedition.model.EtatExpedition;
import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.ExpeditionObserver;

import java.util.ArrayList;
import java.util.List;

/** Observateur concret : tableau de bord de suivi des expeditions. */
public class TableauDeBord implements ExpeditionObserver {
    private final List<String> evenements = new ArrayList<>();

    @Override
    public void etatChange(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat) {
        String message = "[Tableau de bord] " + expedition.getColis().getReference() + " : "
                + ancienEtat.getNom() + " -> " + nouvelEtat.getNom();
        evenements.add(message);
        System.out.println(message);
    }

    public List<String> getEvenements() { return evenements; }
}
