package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * Testes com geradores personalizados para valores extremos e improváveis
 */
public class CalculoIMCExtremosTest {

    /**
     * Gerador personalizado para alturas extremas
     */
    @Provide
    Arbitrary<Double> alturasExtremas() {
        return Arbitraries.of(
            0.5, 0.6, 0.7, 0.8, 0.9,  // Alturas muito baixas
            1.0, 1.1, 1.2, 1.3, 1.4,  // Alturas baixas
            1.5, 1.6, 1.7, 1.8, 1.9,  // Alturas normais
            2.0, 2.1, 2.2, 2.3, 2.4,  // Alturas altas
            2.5, 2.6, 2.7, 2.8, 2.9,  // Alturas muito altas
            3.0                        // Altura máxima
        );
    }

    /**
     * Gerador personalizado para pesos extremos
     */
    @Provide
    Arbitrary<Double> pesosExtremos() {
        return Arbitraries.of(
            0.1, 0.5, 1.0, 2.0, 5.0,    // Pesos muito baixos
            10.0, 20.0, 30.0, 40.0, 50.0, // Pesos baixos
            60.0, 70.0, 80.0, 90.0, 100.0, // Pesos normais
            150.0, 200.0, 250.0, 300.0, 350.0, // Pesos altos
            400.0, 450.0, 500.0          // Pesos muito altos
        );
    }

    /**
     * Gerador para combinações extremas de peso e altura
     */
    @Provide
    Arbitrary<Tuple.Tuple2<Double, Double>> combinacoesExtremas() {
        return Combinators.combine(
            pesosExtremos(),
            alturasExtremas()
        ).as(Tuple::of);
    }

    /**
     * Teste com valores extremos mas válidos
     */
    @Property
    void testeComValoresExtremosValidos(
            @ForAll("pesosExtremos") double peso,
            @ForAll("alturasExtremas") double altura) {
        
        // Verificar se os valores são válidos
        if (CalculoIMC.validarEntrada(peso, altura)) {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Verificar propriedades básicas
            assertThat(imc).isFinite();
            assertThat(imc).isNotNaN();
            assertThat(imc).isGreaterThanOrEqualTo(0);
            assertThat(classificacao).isNotNull();
            assertThat(classificacao).isNotEmpty();
            
            System.out.printf("Peso: %.2f kg, Altura: %.2f m → IMC: %.2f (%s)%n", 
                peso, altura, imc, classificacao);
        }
    }

    /**
     * Teste com combinações extremas específicas
     */
    @Property
    void testeCombinacoesExtremasEspecificas(
            @ForAll("combinacoesExtremas") Tuple.Tuple2<Double, Double> combinacao) {
        
        double peso = combinacao.get1();
        double altura = combinacao.get2();
        
        if (CalculoIMC.validarEntrada(peso, altura)) {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            
            // Verificar se o IMC está em uma faixa razoável
            assertThat(imc).isBetween(0.0, 1000.0);
            
            // Verificar se a classificação é válida
            String classificacao = CalculoIMC.classificarIMC(imc);
            assertThat(classificacao).isIn(
                "Magreza grave", "Magreza moderada", "Magreza leve",
                "Saudável", "Sobrepeso", "Obesidade Grau I",
                "Obesidade Grau II", "Obesidade Grau III"
            );
        }
    }

    /**
     * Teste com valores limítrofes exatos
     */
    @Property
    void testeValoresLimitrofesExatos() {
        // Teste com valores exatamente nos limites
        double[] pesosLimitrofes = {0.1, 500.0};
        double[] alturasLimitrofes = {0.5, 3.0};
        
        for (double peso : pesosLimitrofes) {
            for (double altura : alturasLimitrofes) {
                if (CalculoIMC.validarEntrada(peso, altura)) {
                    double imc = CalculoIMC.calcularIMC(peso, altura);
                    assertThat(imc).isFinite();
                    assertThat(imc).isNotNaN();
                    
                    System.out.printf("Limítrofe - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f%n", 
                        peso, altura, imc);
                }
            }
        }
    }

    /**
     * Teste com valores que causam IMC muito alto
     */
    @Property
    void testeValoresQueCausamIMCMuitoAlto() {
        // Combinações que resultam em IMC muito alto
        double[][] combinacoesAltoIMC = {
            {200.0, 1.0},  // IMC = 200
            {300.0, 1.2},  // IMC = 208.33
            {400.0, 1.4},  // IMC = 204.08
            {500.0, 1.6}   // IMC = 195.31
        };
        
        for (double[] combinacao : combinacoesAltoIMC) {
            double peso = combinacao[0];
            double altura = combinacao[1];
            
            if (CalculoIMC.validarEntrada(peso, altura)) {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                assertThat(imc).isGreaterThan(100); // IMC muito alto
                assertThat(classificacao).isEqualTo("Obesidade Grau III");
                
                System.out.printf("IMC Alto - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f (%s)%n", 
                    peso, altura, imc, classificacao);
            }
        }
    }

    /**
     * Teste com valores que causam IMC muito baixo
     */
    @Property
    void testeValoresQueCausamIMCMuitoBaixo() {
        // Combinações que resultam em IMC muito baixo
        double[][] combinacoesBaixoIMC = {
            {30.0, 3.0},   // IMC = 3.33
            {40.0, 2.8},   // IMC = 5.10
            {50.0, 2.5},   // IMC = 8.0
            {60.0, 2.2}    // IMC = 12.40
        };
        
        for (double[] combinacao : combinacoesBaixoIMC) {
            double peso = combinacao[0];
            double altura = combinacao[1];
            
            if (CalculoIMC.validarEntrada(peso, altura)) {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                assertThat(imc).isLessThan(16); // IMC muito baixo
                assertThat(classificacao).isEqualTo("Magreza grave");
                
                System.out.printf("IMC Baixo - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f (%s)%n", 
                    peso, altura, imc, classificacao);
            }
        }
    }

    /**
     * Teste de robustez com valores aleatórios extremos
     */
    @Property
    void testeRobustezComValoresAleatoriosExtremos(
            @ForAll @DoubleRange(min = 0.01, max = 1000.0) double peso,
            @ForAll @DoubleRange(min = 0.01, max = 10.0) double altura) {
        
        try {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Se chegou até aqui, verificar propriedades básicas
            assertThat(imc).isFinite();
            assertThat(imc).isNotNaN();
            assertThat(classificacao).isNotNull();
            
        } catch (IllegalArgumentException e) {
            // Esperado para valores inválidos
            assertThat(e.getMessage()).isNotNull();
            System.out.printf("Valor rejeitado - Peso: %.2f kg, Altura: %.2f m - Motivo: %s%n", 
                peso, altura, e.getMessage());
        }
    }
}
