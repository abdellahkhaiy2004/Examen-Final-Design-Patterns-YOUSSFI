package ma.enset.expedition.model;

/** Decorateur concret : manutention speciale, +7 DH sur le cout du troncon. */
public class ManutentionSpeciale extends OptionTroncon {

    public ManutentionSpeciale(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double getSupplement() { return 7; }

    @Override
    public String getNomOption() { return "manutention spéciale"; }
}
