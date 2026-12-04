package org.example;
import static org.junit.jupiter.api.Assertions.*;

import org.example.api.CalculFrais;
import org.example.api.MonException;
import org.junit.jupiter.api.Test;

class TestCalculFrais {
	// mon premier test
	@Test
	void testNominal1() throws MonException {
		CalculFrais f = new CalculFrais();
		assertEquals(f.montant(600.0),0.0,0.0001,"message ne cas d'erreur");
	}


}
