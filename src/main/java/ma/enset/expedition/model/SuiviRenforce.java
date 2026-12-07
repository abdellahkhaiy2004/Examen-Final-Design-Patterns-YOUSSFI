package ma.enset.expedition.model;

/** Decorateur concret : suivi renforce, +3 DH sur le cout du troncon. */
public class SuiviRenforce extends OptionTroncon {

    public SuiviRenforce(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double getSupplement() { return 3; }

    @Override
    public String getNomOption() { return "suivi renforcé"; }
}
