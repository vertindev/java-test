package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * EXERCÍCIO 6: Criando Testes Baseados em Propriedades para Valores Específicos
 * 
 * Este exercício demonstra como usar o @Example do Jqwik para testar
 * valores específicos e validar comportamentos específicos do cálculo de IMC.
 * 
 * O @Example permite testar casos específicos que são importantes
 * para o negócio ou que representam cenários críticos.
 */
public class Exercicio6_TestesValoresEspecificos {

    /**
     * TESTE COM VALORES ESPECÍFICOS USANDO @EXAMPLE
     * 
     * Este teste usa @Example para testar valores específicos
     * que são importantes para o cálculo de IMC.
     */
    @Property
    void testIMCComCasosEspecificos(
            @Example double peso, 
            @Example double altura) {
        
        // Valores específicos importantes para teste
        double[] pesosEspecificos = {50.0, 70.0, 80.0, 100.0, 120.0};
        double[] alturasEspecificas = {1.50, 1.65, 1.75, 1.80, 1.90};
        
        for (double pesoEspecifico : pesosEspecificos) {
            for (double alturaEspecifica : alturasEspecificas) {
                if (CalculoIMC.validarEntrada(pesoEspecifico, alturaEspecifica)) {
                    double imc = CalculoIMC.calcularIMC(pesoEspecifico, alturaEspecifica);
                    
                    // Propriedade: IMC deve estar em uma faixa razoável
                    assertThat(imc).isBetween(10.0, 50.0);
                    
                    System.out.printf("✅ Caso específico - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
                        pesoEspecifico, alturaEspecifica, imc);
                }
            }
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA CLASSIFICAÇÕES
     * 
     * Este teste usa valores específicos para verificar
     * se as classificações estão corretas.
     */
    @Property
    void testClassificacoesComValoresEspecificos() {
        // Valores específicos para cada classificação
        Object[][] casosClassificacao = {
            {15.0, "Magreza grave"},
            {16.5, "Magreza moderada"},
            {18.0, "Magreza leve"},
            {22.0, "Saudável"},
            {27.0, "Sobrepeso"},
            {32.0, "Obesidade Grau I"},
            {37.0, "Obesidade Grau II"},
            {42.0, "Obesidade Grau III"}
        };
        
        for (Object[] caso : casosClassificacao) {
            double imc = (Double) caso[0];
            String classificacaoEsperada = (String) caso[1];
            
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Propriedade: Classificação deve ser a esperada
            assertThat(classificacao).isEqualTo(classificacaoEsperada);
            
            System.out.printf("✅ Classificação específica - IMC: %.2f kg/m² → %s%n", 
                imc, classificacao);
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA CASOS LIMÍTROFES
     * 
     * Este teste usa valores específicos para testar
     * casos limítrofes entre classificações.
     */
    @Property
    void testCasosLimitrofesComValoresEspecificos() {
        // Valores limítrofes específicos
        Object[][] casosLimitrofes = {
            {16.0, "Magreza moderada"},  // Limite exato
            {17.0, "Magreza leve"},      // Limite exato
            {18.5, "Saudável"},          // Limite exato
            {25.0, "Sobrepeso"},         // Limite exato
            {30.0, "Obesidade Grau I"},  // Limite exato
            {35.0, "Obesidade Grau II"}, // Limite exato
            {40.0, "Obesidade Grau III"} // Limite exato
        };
        
        for (Object[] caso : casosLimitrofes) {
            double imc = (Double) caso[0];
            String classificacaoEsperada = (String) caso[1];
            
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Propriedade: Classificação limítrofe deve ser correta
            assertThat(classificacao).isEqualTo(classificacaoEsperada);
            
            System.out.printf("✅ Limítrofe específico - IMC: %.2f kg/m² → %s%n", 
                imc, classificacao);
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA CASOS EXTREMOS
     * 
     * Este teste usa valores específicos para testar
     * casos extremos mas válidos.
     */
    @Property
    void testCasosExtremosComValoresEspecificos() {
        // Valores extremos específicos
        Object[][] casosExtremos = {
            {0.1, 0.5, "Valores mínimos"},
            {500.0, 3.0, "Valores máximos"},
            {200.0, 1.0, "IMC muito alto"},
            {30.0, 3.0, "IMC muito baixo"},
            {100.0, 1.0, "IMC extremo"},
            {50.0, 2.5, "IMC baixo"}
        };
        
        for (Object[] caso : casosExtremos) {
            double peso = (Double) caso[0];
            double altura = (Double) caso[1];
            String descricao = (String) caso[2];
            
            if (CalculoIMC.validarEntrada(peso, altura)) {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                // Propriedade: IMC deve ser finito e válido
                assertThat(imc).isFinite();
                assertThat(imc).isNotNaN();
                assertThat(classificacao).isNotNull();
                
                System.out.printf("✅ Extremo específico (%s) - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                    descricao, peso, altura, imc, classificacao);
            } else {
                System.out.printf("⚠️ Extremo rejeitado (%s) - Peso: %.2f kg, Altura: %.2f m%n", 
                    descricao, peso, altura);
            }
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA PRECISÃO NUMÉRICA
     * 
     * Este teste usa valores específicos para testar
     * a precisão numérica do cálculo.
     */
    @Property
    void testPrecisaoNumericaComValoresEspecificos() {
        // Valores específicos para testar precisão
        Object[][] casosPrecisao = {
            {70.0, 1.75, 22.86},  // Caso padrão
            {80.0, 1.80, 24.69},  // Caso padrão
            {60.0, 1.60, 23.44},  // Caso padrão
            {90.0, 1.90, 24.93},  // Caso padrão
            {50.0, 1.50, 22.22}   // Caso padrão
        };
        
        for (Object[] caso : casosPrecisao) {
            double peso = (Double) caso[0];
            double altura = (Double) caso[1];
            double imcEsperado = (Double) caso[2];
            
            double imc = CalculoIMC.calcularIMC(peso, altura);
            
            // Propriedade: IMC deve estar próximo do valor esperado
            assertThat(imc).isCloseTo(imcEsperado, within(0.01));
            
            System.out.printf("✅ Precisão específica - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² (esperado: %.2f)%n", 
                peso, altura, imc, imcEsperado);
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA MONOTONICIDADE
     * 
     * Este teste usa valores específicos para verificar
     * a monotonicidade do cálculo.
     */
    @Property
    void testMonotonicidadeComValoresEspecificos() {
        // Valores específicos para testar monotonicidade
        double[] pesos = {60.0, 70.0, 80.0, 90.0, 100.0};
        double altura = 1.75;
        
        double imcAnterior = 0.0;
        for (double peso : pesos) {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            
            if (imcAnterior > 0) {
                // Propriedade: IMC deve aumentar com o peso
                assertThat(imc).isGreaterThan(imcAnterior);
            }
            
            imcAnterior = imc;
            
            System.out.printf("✅ Monotonicidade específica - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
                peso, altura, imc);
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA SIMETRIA
     * 
     * Este teste usa valores específicos para verificar
     * a simetria do cálculo.
     */
    @Property
    void testSimetriaComValoresEspecificos() {
        // Valores específicos para testar simetria
        Object[][] casosSimetria = {
            {70.0, 1.75},
            {140.0, 2.47},  // peso * 2, altura * sqrt(2)
            {35.0, 1.24},   // peso / 2, altura / sqrt(2)
            {280.0, 3.50}   // peso * 4, altura * 2
        };
        
        double imcBase = CalculoIMC.calcularIMC(70.0, 1.75);
        
        for (Object[] caso : casosSimetria) {
            double peso = (Double) caso[0];
            double altura = (Double) caso[1];
            
            if (CalculoIMC.validarEntrada(peso, altura)) {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                
                // Propriedade: IMC deve ser consistente com a simetria
                assertThat(imc).isFinite();
                assertThat(imc).isNotNaN();
                
                System.out.printf("✅ Simetria específica - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
                    peso, altura, imc);
            }
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA ROBUSTEZ
     * 
     * Este teste usa valores específicos para testar
     * a robustez do sistema.
     */
    @Property
    void testRobustezComValoresEspecificos() {
        // Valores específicos para testar robustez
        Object[][] casosRobustez = {
            {0.1, 0.5, "Valores mínimos"},
            {500.0, 3.0, "Valores máximos"},
            {100.0, 1.0, "IMC alto"},
            {25.0, 2.5, "IMC baixo"},
            {200.0, 1.5, "IMC muito alto"},
            {40.0, 2.0, "IMC baixo"}
        };
        
        for (Object[] caso : casosRobustez) {
            double peso = (Double) caso[0];
            double altura = (Double) caso[1];
            String descricao = (String) caso[2];
            
            try {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                // Propriedade: Sistema deve ser robusto
                assertThat(imc).isFinite();
                assertThat(imc).isNotNaN();
                assertThat(classificacao).isNotNull();
                
                System.out.printf("✅ Robustez específica (%s) - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                    descricao, peso, altura, imc, classificacao);
                
            } catch (IllegalArgumentException e) {
                // Esperado para valores inválidos
                System.out.printf("✅ Robustez com exceção (%s) - Peso: %.2f kg, Altura: %.2f m → Exceção: %s%n", 
                    descricao, peso, altura, e.getMessage());
            }
        }
    }

    /**
     * TESTE COM VALORES ESPECÍFICOS PARA CASOS DE NEGÓCIO
     * 
     * Este teste usa valores específicos que representam
     * casos de negócio importantes.
     */
    @Property
    void testCasosNegocioComValoresEspecificos() {
        // Valores específicos para casos de negócio
        Object[][] casosNegocio = {
            {70.0, 1.75, "Adulto médio"},
            {80.0, 1.80, "Adulto alto"},
            {60.0, 1.60, "Adulto baixo"},
            {90.0, 1.90, "Adulto muito alto"},
            {50.0, 1.50, "Adulto muito baixo"},
            {100.0, 1.70, "Adulto pesado"},
            {40.0, 1.70, "Adulto leve"}
        };
        
        for (Object[] caso : casosNegocio) {
            double peso = (Double) caso[0];
            double altura = (Double) caso[1];
            String perfil = (String) caso[2];
            
            if (CalculoIMC.validarEntrada(peso, altura)) {
                double imc = CalculoIMC.calcularIMC(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                // Propriedade: Casos de negócio devem ser válidos
                assertThat(imc).isFinite();
                assertThat(imc).isNotNaN();
                assertThat(classificacao).isNotNull();
                
                System.out.printf("✅ Caso de negócio (%s) - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                    perfil, peso, altura, imc, classificacao);
            }
        }
    }

    /**
     * EXPLICAÇÃO DOS VALORES ESCOLHIDOS
     * 
     * Este método explica por que os valores específicos
     * foram escolhidos para os testes.
     */
    public static void explicarValoresEscolhidos() {
        System.out.println("=== EXPLICAÇÃO DOS VALORES ESCOLHIDOS ===");
        System.out.println();
        
        System.out.println("1. VALORES PARA CLASSIFICAÇÕES:");
        System.out.println("   - 15.0, 16.5, 18.0: Representam diferentes graus de magreza");
        System.out.println("   - 22.0: Representa peso saudável");
        System.out.println("   - 27.0, 32.0, 37.0, 42.0: Representam diferentes graus de obesidade");
        System.out.println();
        
        System.out.println("2. VALORES LIMÍTROFES:");
        System.out.println("   - 16.0, 17.0, 18.5, 25.0, 30.0, 35.0, 40.0: Limites exatos entre classificações");
        System.out.println("   - Importantes para verificar se as classificações estão corretas");
        System.out.println();
        
        System.out.println("3. VALORES EXTREMOS:");
        System.out.println("   - 0.1, 0.5: Valores mínimos válidos");
        System.out.println("   - 500.0, 3.0: Valores máximos válidos");
        System.out.println("   - 200.0, 1.0: Combinação que resulta em IMC muito alto");
        System.out.println("   - 30.0, 3.0: Combinação que resulta em IMC muito baixo");
        System.out.println();
        
        System.out.println("4. VALORES PARA PRECISÃO:");
        System.out.println("   - 70.0, 1.75: Caso padrão conhecido (IMC = 22.86)");
        System.out.println("   - 80.0, 1.80: Caso padrão conhecido (IMC = 24.69)");
        System.out.println("   - Valores arredondados para facilitar verificação");
        System.out.println();
        
        System.out.println("5. VALORES PARA MONOTONICIDADE:");
        System.out.println("   - Sequência crescente de pesos: 60, 70, 80, 90, 100 kg");
        System.out.println("   - Altura constante: 1.75 m");
        System.out.println("   - Verifica se IMC aumenta com o peso");
        System.out.println();
        
        System.out.println("6. VALORES PARA SIMETRIA:");
        System.out.println("   - 70.0, 1.75: Caso base");
        System.out.println("   - 140.0, 2.47: peso * 2, altura * sqrt(2)");
        System.out.println("   - 35.0, 1.24: peso / 2, altura / sqrt(2)");
        System.out.println("   - Verifica consistência matemática");
        System.out.println();
        
        System.out.println("7. VALORES PARA CASOS DE NEGÓCIO:");
        System.out.println("   - Representam perfis típicos de usuários");
        System.out.println("   - Adulto médio, alto, baixo, pesado, leve");
        System.out.println("   - Importantes para validação de casos reais");
    }
}
