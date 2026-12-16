package gui;

import javax.swing.*;
import java.awt.*;

public class ModuloDati {
    private JPanel pannello;
    private JPanel pannelloCampi;

    {
        $$$setupUI$$$();
    }

    public ModuloDati(String[] etichette, JComponent[] campi) {
        if (etichette.length != campi.length) {
            throw new IllegalArgumentException("Il numero di campi deve coincidere con le etichette.");
        }
        for (int i = 0; i < etichette.length; i++) {
            JLabel etichetta = new JLabel(etichette[i]);
            etichetta.setLabelFor(campi[i]);
            GridBagConstraints posizione = new GridBagConstraints();
            posizione.gridx = 0;
            posizione.gridy = i;
            posizione.anchor = GridBagConstraints.WEST;
            posizione.insets = new Insets(5, 5, 5, 10);
            pannelloCampi.add(etichetta, posizione);
            posizione = new GridBagConstraints();
            posizione.gridx = 1;
            posizione.gridy = i;
            posizione.weightx = 1;
            posizione.fill = GridBagConstraints.HORIZONTAL;
            posizione.insets = new Insets(5, 0, 5, 5);
            pannelloCampi.add(campi[i], posizione);
        }
    }

    public JPanel getPannello() {
        return pannello;
    }

    private void $$$setupUI$$$() {
        pannello = new JPanel(new GridBagLayout());
        pannello.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        pannelloCampi = new JPanel(new GridBagLayout());

        GridBagConstraints posizione = new GridBagConstraints();
        posizione.gridx = 0;
        posizione.gridy = 0;
        posizione.weightx = 1;
        posizione.weighty = 1;
        posizione.fill = GridBagConstraints.BOTH;
        posizione.insets = new Insets(5, 5, 5, 5);
        pannello.add(pannelloCampi, posizione);
    }

    public JComponent $$$getRootComponent$$$() {
        return pannello;
    }
}
