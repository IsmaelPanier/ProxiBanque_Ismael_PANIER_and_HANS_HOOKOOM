package com.javaentreprise.proxibanquesi.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConseillerTest {
    private final Conseiller conseiller = new Conseiller("Durand", "Alex", null);

    @Test
    void limiteDeDixClients() {
        for (int i = 0; i < 10; i++) {
            conseiller.ajouterClient(nouveauClient());
        }
        assertThrows(IllegalStateException.class, () -> conseiller.ajouterClient(nouveauClient()));
        assertEquals(10, conseiller.getClients().size());
    }

    @Test
    void clientDejaPresentRefuse() {
        Client client = nouveauClient();
        conseiller.ajouterClient(client);
        assertThrows(IllegalStateException.class, () -> conseiller.ajouterClient(client));
    }

    @Test
    void changementDeConseiller() {
        Client client = nouveauClient();
        Conseiller nouveau = new Conseiller("Petit", "Lou", null);
        conseiller.ajouterClient(client);
        nouveau.ajouterClient(client);
        assertTrue(conseiller.getClients().isEmpty());
        assertSame(nouveau, client.getConseiller());
    }

    private static Client nouveauClient() {
        return new Client("Martin", "Camille", null, null, null, null, TypeClient.PARTICULIER);
    }
}
