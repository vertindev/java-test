package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * Testes para analisar contraprovações geradas pelo Jqwik
 * Estes testes são propositalmente falhos para demonstrar como o Jqwik
 * gera contraexemplos e identifica problemas
 */
public class CalculoIMCContraprovasTest {

    /**
     * Teste propositalmente falho para demonstrar contraprovações
     * Este teste falhará quando altura = 0, demonstrando divisão por zero
     */
    @Property
    void testePropositalmenteFalhoSemRestricoes(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará quando altura = 0
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que sempre deve ser verdadeira
        assertThat(imc).isGreaterThanOrEqualTo(0);
    }

    /**
     * Teste que falha com valores negativos
     * Demonstra como o Jqwik identifica valores inválidos
     */
    @Property
    void testeFalhaComValoresNegativos(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará com valores negativos
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc).isFinite();
    }

    /**
     * Teste que falha com valores muito altos
     * Demonstra como o Jqwik identifica valores extremos
     */
    @Property
    void testeFalhaComValoresMuitoAltos(
            @ForAll double peso,
            @ForAll double altura) {
        
        // Este teste falhará com valores muito altos
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc).isLessThan(1000.0);
    }

    /**
     * Teste que demonstra comportamento incorreto da classificação
     * com valores extremos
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
    }

    /**
     * Teste que demonstra problemas de precisão numérica
     */
    @Property
    void testePrecisaoNumerica(
            @ForAll @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // Propriedade que pode falhar devido a problemas de precisão
        assertThat(imc).isNotNaN();
        assertThat(imc).isFinite();
    }

    /**
     * Teste que demonstra problemas de validação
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
        } else {
            // Se inválido, deve lançar exceção
            assertThatThrownBy(() -> CalculoIMC.calcularIMC(peso, altura))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    /**
     * Teste que demonstra problemas de simetria
     */
    @Property
    void testeSimetriaProblemas(
            @ForAll @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        double imc2 = CalculoIMC.calcularIMC(peso * 2, altura * Math.sqrt(2));
        
        // Propriedade que pode falhar devido a problemas de precisão
        assertThat(imc1).isCloseTo(imc2, within(0.1));
    }

    /**
     * Teste que demonstra problemas de monotonicidade
     */
    @Property
    void testeMonotonicidadeProblemas(
            @ForAll @DoubleRange(min = 0.1, max = 499.0) double peso,
            @ForAll @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        double imc2 = CalculoIMC.calcularIMC(peso + 1.0, altura);
        
        // Propriedade que deve ser verdadeira
        assertThat(imc2).isGreaterThan(imc1);
    }

    /**
     * Teste que demonstra problemas de consistência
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
    }

    /**
     * Teste que demonstra problemas de robustez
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
            
        } catch (Exception e) {
            // Se há exceção, deve ser IllegalArgumentException
            assertThat(e).isInstanceOf(IllegalArgumentException.class);
        }
    }

    /**
     * Método para demonstrar como analisar contraprovações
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
    }
}
