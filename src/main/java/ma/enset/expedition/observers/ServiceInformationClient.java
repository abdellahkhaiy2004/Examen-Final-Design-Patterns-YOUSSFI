package ma.enset.expedition.observers;

import ma.enset.expedition.model.EtatExpedition;
import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.ExpeditionObserver;

import java.util.ArrayList;
import java.util.List;

/** Observateur concret : informe le client de l'avancement de son colis. */
public class ServiceInformationClient implements ExpeditionObserver {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void etatChange(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat) {
        String message = "[Info client] Votre colis " + expedition.getColis().getReference()
                + " est maintenant : " + nouvelEtat.getNom();
        messages.add(message);
        System.out.println(message);
    }

    public List<String> getMessages() { return messages; }
}
