package org.example;

import org.example.model.Commande;
import org.example.service.RemiseTauxFixe;
import org.example.service.RemiseTauxVariable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RemiseTests {

    @Test
    public void fixedRateRemise_shouldSubtractPercentage() {
        double montant = 1000.0;
        RemiseTauxFixe fixe = new RemiseTauxFixe(0.10); // 10%

        double reduction = fixe.calculer(montant);
        assertEquals(100.0, reduction, 1e-9);
    }

    @Test
    public void variableRemise_whenBelowThreshold_shouldBeZero() {
        double montant = 500.0;
        RemiseTauxVariable var = new RemiseTauxVariable();

        double reduction = var.calculer(montant);
        assertEquals(0.0, reduction, 1e-9);
    }

    @Test
    public void variableRemise_whenAboveThreshold_shouldApply2Percent() {
        double montant = 2000.0;
        RemiseTauxVariable var = new RemiseTauxVariable();

        double reduction = var.calculer(montant);
        assertEquals(2000.0 * 0.02, reduction, 1e-9);
    }

    @Test
    public void commande_applyRemise_shouldReturnCorrectNetAmount() {
        double montant = 1000.0;
        Commande cmd = new Commande(montant, new RemiseTauxFixe(0.10));

        double net = cmd.apply_remise();
        assertEquals(900.0, net, 1e-9);
    }
}
