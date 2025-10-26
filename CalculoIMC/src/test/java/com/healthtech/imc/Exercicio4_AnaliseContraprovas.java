package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * EXERCÍCIO 4: Analisando Contraprovações Geradas pelo Jqwik
 * 
 * Este exercício demonstra como analisar contraprovações (contraexemplos)
 * geradas automaticamente pelo Jqwik quando uma propriedade falha.
 * 
 * Contraprovações são casos específicos que fazem uma propriedade falhar,
 * e o Jqwik encontra automaticamente o menor caso que quebra a propriedade.
 */
public class Exercicio4_AnaliseContraprovas {

    /**
     * TESTE PROPOSITALMENTE FALHO SEM RESTRIÇÕES
     * 
     * Este teste é propositalmente falho para demonstrar como o Jqwik
     * gera contraprovações. Ele falhará quando altura = 0, demonstrando
     * divisão por zero.
     */
    @Property
    void testePropositalmenteFalhoSemRestricoes(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará quando altura = 0
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que sempre deve ser verdadeira
        assertThat(imc).isGreaterThanOrEqualTo(0);
        
        System.out.printf("✅ Teste passou - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * TESTE QUE FALHA COM VALORES NEGATIVOS
     * 
     * Este teste demonstra como o Jqwik identifica valores inválidos
     * e gera contraprovações para eles.
     */
    @Property
    void testeFalhaComValoresNegativos(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará com valores negativos
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc).isFinite();
        
        System.out.printf("✅ Teste passou - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * TESTE QUE FALHA COM VALORES MUITO ALTOS
     * 
     * Este teste demonstra como o Jqwik identifica valores extremos
     * que podem causar problemas.
     */
    @Property
    void testeFalhaComValoresMuitoAltos(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará com valores muito altos
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc).isLessThan(1000.0);
        
        System.out.printf("✅ Teste passou - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE CLASSIFICAÇÃO
     * 
     * Este teste pode falhar com valores extremos que produzem
     * classificações incorretas.
     */
    @Property
    void testeClassificacaoComValoresExtremos(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste pode falhar com valores extremos
        double imc = CalculoIMC.calcularIMC(peso, altura);
        String classificacao = CalculoIMC.classificarIMC(imc);
        
        // Propriedade que deve ser verdadeira
        assertThat(classificacao).isNotNull();
        assertThat(classificacao).isNotEmpty();
        
        System.out.printf("✅ Classificação válida - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
            peso, altura, imc, classificacao);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE PRECISÃO NUMÉRICA
     * 
     * Este teste pode falhar devido a problemas de precisão
     * em cálculos com números decimais.
     */
    @Property
    void testePrecisaoNumerica(
            @ForAll @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que pode falhar devido a problemas de precisão
        assertThat(imc).isNotNaN();
        assertThat(imc).isFinite();
        
        System.out.printf("✅ Precisão numérica - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE VALIDAÇÃO
     * 
     * Este teste verifica se a validação é consistente
     * com o comportamento do cálculo.
     */
    @Property
    void testeValidacaoInconsistente(
            @ForAll double peso,
            @ForAll double altura) {
        
        boolean isValid = CalculoIMC.validarEntrada(peso, altura);
        
        if (isValid) {
            // Se válido, deve conseguir calcular
            double imc = CalculoIMC.calcularIMC(peso, altura);
            assertThat(imc).isFinite();
            
            System.out.printf("✅ Validação consistente - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
                peso, altura, imc);
        } else {
            // Se inválido, deve lançar exceção
            assertThatThrownBy(() -> CalculoIMC.calcularIMC(peso, altura))
                .isInstanceOf(IllegalArgumentException.class);
            
            System.out.printf("✅ Validação rejeitou - Peso: %.2f kg, Altura: %.2f m → Exceção lançada%n", 
                peso, altura);
        }
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE SIMETRIA
     * 
     * Este teste pode falhar devido a problemas de precisão
     * em cálculos simétricos.
     */
    @Property
    void testeSimetriaProblemas(
            @ForAll @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        double imc2 = CalculoIMC.calcularIMC(peso * 2, altura * Math.sqrt(2));
        
        // Propriedade que pode falhar devido a problemas de precisão
        assertThat(imc1).isCloseTo(imc2, within(0.1));
        
        System.out.printf("✅ Simetria - Peso: %.2f kg, Altura: %.2f m → IMC1: %.2f, IMC2: %.2f kg/m²%n", 
            peso, altura, imc1, imc2);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE MONOTONICIDADE
     * 
     * Este teste verifica se a monotonicidade é mantida
     * em todos os casos.
     */
    @Property
    void testeMonotonicidadeProblemas(
            @ForAll @DoubleRange(min = 0.1, max = 499.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        double imc2 = CalculoIMC.calcularIMC(peso + 1.0, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc2).isGreaterThan(imc1);
        
        System.out.printf("✅ Monotonicidade - Peso1: %.2f kg, Peso2: %.2f kg, Altura: %.2f m → IMC1: %.2f, IMC2: %.2f kg/m²%n", 
            peso, peso + 1.0, altura, imc1, imc2);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE CONSISTÊNCIA
     * 
     * Este teste verifica se a consistência é mantida
     * em todos os casos.
     */
    @Property
    void testeConsistenciaProblemas(
            @ForAll @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        String classificacao = CalculoIMC.classificarIMC(imc);
        
        // Propriedade que deve ser verdadeira
        assertThat(classificacao).isIn(
            "Magreza grave", "Magreza moderada", "Magreza leve",
            "Saudável", "Sobrepeso", "Obesidade Grau I",
            "Obesidade Grau II", "Obesidade Grau III"
        );
        
        System.out.printf("✅ Consistência - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
            peso, altura, imc, classificacao);
    }

    /**
     * TESTE QUE DEMONSTRA PROBLEMAS DE ROBUSTEZ
     * 
     * Este teste verifica se o sistema é robusto
     * em todos os casos.
     */
    @Property
    void testeRobustezProblemas(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste pode falhar com valores extremos
        try {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Propriedades que devem ser verdadeiras
            assertThat(imc).isFinite();
            assertThat(classificacao).isNotNull();
            
            System.out.printf("✅ Robustez - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                peso, altura, imc, classificacao);
            
        } catch (Exception e) {
            // Se há exceção, deve ser IllegalArgumentException
            assertThat(e).isInstanceOf(IllegalArgumentException.class);
            
            System.out.printf("✅ Robustez com exceção - Peso: %.2f kg, Altura: %.2f m → Exceção: %s%n", 
                peso, altura, e.getMessage());
        }
    }

    /**
     * MÉTODO PARA DEMONSTRAR COMO ANALISAR CONTRAPROVAÇÕES
     * 
     * Este método explica como interpretar as contraprovações
     * geradas pelo Jqwik.
     */
    public static void analisarContraprovas() {
        System.out.println("=== ANÁLISE DE CONTRAPROVAÇÕES DO JQWIK ===");
        System.out.println();
        
        System.out.println("1. CONTRAEXEMPLOS COMUNS ENCONTRADOS:");
        System.out.println("   - Altura = 0.0 → Causa divisão por zero");
        System.out.println("   - Peso negativo → Produz IMC negativo");
        System.out.println("   - Valores muito altos → Causa overflow");
        System.out.println("   - Valores muito baixos → Causa underflow");
        System.out.println();
        
        System.out.println("2. IMPACTO DOS PROBLEMAS:");
        System.out.println("   - Divisão por zero: Pode crashar o programa");
        System.out.println("   - IMC negativo: Classificação incorreta");
        System.out.println("   - Overflow: Resultados incorretos");
        System.out.println("   - Underflow: Perda de precisão");
        System.out.println();
        
        System.out.println("3. SOLUÇÕES RECOMENDADAS:");
        System.out.println("   - Implementar validação rigorosa");
        System.out.println("   - Tratar casos especiais (zero, negativos)");
        System.out.println("   - Adicionar limites razoáveis");
        System.out.println("   - Implementar tratamento de exceções");
        System.out.println();
        
        System.out.println("4. BENEFÍCIOS DOS TESTES BASEADOS EM PROPRIEDADES:");
        System.out.println("   - Identificação automática de casos extremos");
        System.out.println("   - Descoberta de bugs ocultos");
        System.out.println("   - Maior cobertura com menos código");
        System.out.println("   - Validação de propriedades matemáticas");
        System.out.println();
        
        System.out.println("5. COMO INTERPRETAR CONTRAPROVAÇÕES:");
        System.out.println("   - O Jqwik encontra o menor caso que quebra a propriedade");
        System.out.println("   - Analise por que esse caso específico falha");
        System.out.println("   - Determine se é um bug real ou uma limitação esperada");
        System.out.println("   - Implemente correções ou ajuste as propriedades");
    }
}
