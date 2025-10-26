package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * EXERCÍCIO 3: Gerando Conjuntos Diversificados de Dados
 * 
 * Este exercício demonstra como criar geradores personalizados para testar
 * valores extremos e improváveis que podem revelar problemas ocultos no código.
 */
public class Exercicio3_GeradoresDiversificados {

    /**
     * GERADOR PERSONALIZADO: Alturas extremas
     * 
     * Este gerador produz valores de altura que incluem casos extremos
     * e improváveis para testar a robustez do sistema.
     */
    @Provide
    Arbitrary<Double> alturasExtremas() {
        return Arbitraries.of(
            // Alturas muito baixas (casos extremos)
            0.1, 0.2, 0.3, 0.4, 0.5,
            
            // Alturas baixas (casos improváveis)
            0.6, 0.7, 0.8, 0.9, 1.0,
            
            // Alturas normais baixas
            1.1, 1.2, 1.3, 1.4, 1.5,
            
            // Alturas normais
            1.6, 1.7, 1.8, 1.9, 2.0,
            
            // Alturas altas
            2.1, 2.2, 2.3, 2.4, 2.5,
            
            // Alturas muito altas (casos extremos)
            2.6, 2.7, 2.8, 2.9, 3.0,
            
            // Alturas extremamente altas (casos improváveis)
            3.5, 4.0, 4.5, 5.0
        );
    }

    /**
     * GERADOR PERSONALIZADO: Pesos extremos
     * 
     * Este gerador produz valores de peso que incluem casos extremos
     * e improváveis para testar a robustez do sistema.
     */
    @Provide
    Arbitrary<Double> pesosExtremos() {
        return Arbitraries.of(
            // Pesos muito baixos (casos extremos)
            0.1, 0.5, 1.0, 2.0, 5.0,
            
            // Pesos baixos (casos improváveis)
            10.0, 20.0, 30.0, 40.0, 50.0,
            
            // Pesos normais baixos
            60.0, 70.0, 80.0, 90.0, 100.0,
            
            // Pesos normais
            110.0, 120.0, 130.0, 140.0, 150.0,
            
            // Pesos altos
            160.0, 180.0, 200.0, 220.0, 250.0,
            
            // Pesos muito altos (casos extremos)
            300.0, 350.0, 400.0, 450.0, 500.0,
            
            // Pesos extremamente altos (casos improváveis)
            600.0, 700.0, 800.0, 900.0, 1000.0
        );
    }

    /**
     * GERADOR PERSONALIZADO: Combinações extremas
     * 
     * Este gerador produz combinações específicas de peso e altura
     * que são conhecidas por causar problemas ou resultados interessantes.
     */
    @Provide
    Arbitrary<Tuple.Tuple2<Double, Double>> combinacoesExtremas() {
        return Arbitraries.of(
            // Combinações que resultam em IMC muito baixo
            Tuple.of(30.0, 3.0),   // IMC = 3.33
            Tuple.of(40.0, 2.8),   // IMC = 5.10
            Tuple.of(50.0, 2.5),   // IMC = 8.0
            Tuple.of(60.0, 2.2),   // IMC = 12.40
            
            // Combinações que resultam em IMC muito alto
            Tuple.of(200.0, 1.0),  // IMC = 200
            Tuple.of(300.0, 1.2),  // IMC = 208.33
            Tuple.of(400.0, 1.4),  // IMC = 204.08
            Tuple.of(500.0, 1.6),  // IMC = 195.31
            
            // Combinações limítrofes
            Tuple.of(0.1, 0.5),    // Limite inferior
            Tuple.of(500.0, 3.0),  // Limite superior
            Tuple.of(250.0, 1.5),  // Meio termo extremo
            
            // Combinações que testam precisão
            Tuple.of(70.0, 1.75),  // Caso padrão
            Tuple.of(80.0, 1.80),  // Caso padrão
            Tuple.of(90.0, 1.85)   // Caso padrão
        );
    }

    /**
     * TESTE COM VALORES EXTREMOS MAS VÁLIDOS
     * 
     * Este teste usa os geradores personalizados para validar
     * o comportamento do IMC em casos extremos mas válidos.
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
            
            System.out.printf("✅ Valores extremos válidos - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                peso, altura, imc, classificacao);
        } else {
            System.out.printf("⚠️ Valores extremos inválidos - Peso: %.2f kg, Altura: %.2f m → Rejeitados%n", 
                peso, altura);
        }
    }

    /**
     * TESTE COM COMBINAÇÕES EXTREMAS ESPECÍFICAS
     * 
     * Este teste usa combinações pré-definidas para testar
     * casos específicos que podem revelar problemas.
     */
    @Property
    void testeCombinacoesExtremasEspecificas(
            @ForAll("combinacoesExtremas") Tuple.Tuple2<Double, Double> combinacao) {
        
        double peso = combinacao.get1();
        double altura = combinacao.get2();
        
        if (CalculoIMC.validarEntrada(peso, altura)) {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Verificar se o IMC está em uma faixa razoável
            assertThat(imc).isBetween(0.0, 1000.0);
            
            // Verificar se a classificação é válida
            assertThat(classificacao).isIn(
                "Magreza grave", "Magreza moderada", "Magreza leve",
                "Saudável", "Sobrepeso", "Obesidade Grau I",
                "Obesidade Grau II", "Obesidade Grau III"
            );
            
            System.out.printf("✅ Combinação extrema - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                peso, altura, imc, classificacao);
        } else {
            System.out.printf("⚠️ Combinação extrema inválida - Peso: %.2f kg, Altura: %.2f m → Rejeitada%n", 
                peso, altura);
        }
    }

    /**
     * TESTE COM VALORES QUE CAUSAM IMC MUITO ALTO
     * 
     * Este teste específico valida o comportamento quando
     * o IMC resulta em valores muito altos.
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
                
                System.out.printf("✅ IMC muito alto - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                    peso, altura, imc, classificacao);
            } else {
                System.out.printf("⚠️ IMC muito alto rejeitado - Peso: %.2f kg, Altura: %.2f m%n", 
                    peso, altura);
            }
        }
    }

    /**
     * TESTE COM VALORES QUE CAUSAM IMC MUITO BAIXO
     * 
     * Este teste específico valida o comportamento quando
     * o IMC resulta em valores muito baixos.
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
                
                System.out.printf("✅ IMC muito baixo - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                    peso, altura, imc, classificacao);
            } else {
                System.out.printf("⚠️ IMC muito baixo rejeitado - Peso: %.2f kg, Altura: %.2f m%n", 
                    peso, altura);
            }
        }
    }

    /**
     * TESTE DE ROBUSTEZ COM VALORES ALEATÓRIOS EXTREMOS
     * 
     * Este teste usa valores aleatórios em faixas muito amplas
     * para testar a robustez do sistema.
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
            
            System.out.printf("✅ Robustez aleatória - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                peso, altura, imc, classificacao);
            
        } catch (IllegalArgumentException e) {
            // Esperado para valores inválidos
            assertThat(e.getMessage()).isNotNull();
            System.out.printf("✅ Validação robustez - Peso: %.2f kg, Altura: %.2f m → Rejeitado: %s%n", 
                peso, altura, e.getMessage());
        }
    }

    /**
     * TESTE COM VALORES LIMÍTROFES EXATOS
     * 
     * Este teste usa valores exatamente nos limites para
     * verificar o comportamento limítrofe.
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
                    
                    System.out.printf("✅ Limítrofe exato - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
                        peso, altura, imc);
                } else {
                    System.out.printf("⚠️ Limítrofe rejeitado - Peso: %.2f kg, Altura: %.2f m%n", 
                        peso, altura);
                }
            }
        }
    }
}
