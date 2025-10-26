package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * EXERCÍCIO 2: Criando Testes Baseados em Propriedades com Jqwik
 * 
 * Este exercício demonstra como implementar testes baseados em propriedades
 * usando o framework Jqwik para garantir que o cálculo de IMC sempre produza
 * resultados matematicamente corretos.
 */
public class Exercicio2_TestesPropriedadesJqwik {

    /**
     * PROPRIEDADE PRINCIPAL: IMC nunca deve ser negativo
     * 
     * Esta é a propriedade fundamental que garante que o cálculo de IMC
     * sempre produza um resultado não-negativo para valores válidos.
     * 
     * @param peso peso em quilogramas (gerado automaticamente pelo Jqwik)
     * @param altura altura em metros (gerado automaticamente pelo Jqwik)
     */
    @Property
    void imcNuncaDeveSerNegativo(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        // Calcular o IMC usando a fórmula padrão
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // PROPRIEDADE: IMC deve sempre ser maior ou igual a zero
        assertThat(imc).isGreaterThanOrEqualTo(0);
        
        // Log para demonstrar os valores testados
        System.out.printf("✅ Teste passou - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * PROPRIEDADE: IMC deve ser finito e não NaN
     * 
     * Garante que o cálculo nunca resulte em valores infinitos ou NaN,
     * o que poderia indicar problemas matemáticos.
     */
    @Property
    void imcDeveSerFinito(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        // PROPRIEDADE: IMC deve ser um número finito válido
        assertThat(imc).isFinite();
        assertThat(imc).isNotNaN();
        
        System.out.printf("✅ IMC finito - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m²%n", 
            peso, altura, imc);
    }

    /**
     * PROPRIEDADE: Monotonicidade - IMC aumenta com o peso
     * 
     * Garante que se o peso aumenta (mantendo a altura constante),
     * o IMC também aumenta. Esta é uma propriedade matemática fundamental.
     */
    @Property
    void imcAumentaComPeso(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 499.0) double peso1,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        // Garantir que peso2 seja válido
        Assume.that(peso1 < 499.0);
        
        double peso2 = peso1 + 1.0; // Incrementar peso
        double imc1 = CalculoIMC.calcularIMC(peso1, altura);
        double imc2 = CalculoIMC.calcularIMC(peso2, altura);
        
        // PROPRIEDADE: IMC deve aumentar quando o peso aumenta
        assertThat(imc2).isGreaterThan(imc1);
        
        System.out.printf("✅ Monotonicidade peso - Peso1: %.2f → Peso2: %.2f kg, Altura: %.2f m → IMC1: %.2f → IMC2: %.2f kg/m²%n", 
            peso1, peso2, altura, imc1, imc2);
    }

    /**
     * PROPRIEDADE: Monotonicidade - IMC diminui com a altura
     * 
     * Garante que se a altura aumenta (mantendo o peso constante),
     * o IMC diminui. Esta é outra propriedade matemática fundamental.
     */
    @Property
    void imcDiminuiComAltura(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 2.9) double altura1) {
        
        // Garantir que altura2 seja válida
        Assume.that(altura1 < 2.9);
        
        double altura2 = altura1 + 0.1; // Incrementar altura
        double imc1 = CalculoIMC.calcularIMC(peso, altura1);
        double imc2 = CalculoIMC.calcularIMC(peso, altura2);
        
        // PROPRIEDADE: IMC deve diminuir quando a altura aumenta
        assertThat(imc2).isLessThan(imc1);
        
        System.out.printf("✅ Monotonicidade altura - Peso: %.2f kg, Altura1: %.2f → Altura2: %.2f m → IMC1: %.2f → IMC2: %.2f kg/m²%n", 
            peso, altura1, altura2, imc1, imc2);
    }

    /**
     * PROPRIEDADE: Consistência da classificação
     * 
     * Garante que a classificação do IMC sempre retorne uma das
     * categorias válidas definidas pela OMS.
     */
    @Property
    void classificacaoDeveSerConsistente(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        String classificacao = CalculoIMC.classificarIMC(imc);
        
        // PROPRIEDADE: Classificação deve ser uma das opções válidas
        assertThat(classificacao).isNotNull();
        assertThat(classificacao).isNotEmpty();
        assertThat(classificacao).isIn(
            "Magreza grave", "Magreza moderada", "Magreza leve",
            "Saudável", "Sobrepeso", "Obesidade Grau I",
            "Obesidade Grau II", "Obesidade Grau III"
        );
        
        System.out.printf("✅ Classificação consistente - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
            peso, altura, imc, classificacao);
    }

    /**
     * PROPRIEDADE: Validação de entrada
     * 
     * Garante que valores inválidos sejam rejeitados adequadamente
     * e que valores válidos sejam aceitos.
     */
    @Property
    void validacaoDeveRejeitarValoresInvalidos(
            @ForAll @Negative double pesoNegativo,
            @ForAll @Negative double alturaNegativa) {
        
        // PROPRIEDADE: Valores negativos devem ser rejeitados
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(pesoNegativo, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Peso deve ser maior que zero");
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(70.0, alturaNegativa))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Altura deve ser maior que zero");
        
        System.out.printf("✅ Validação negativos - Peso negativo: %.2f kg, Altura negativa: %.2f m → Rejeitados corretamente%n", 
            pesoNegativo, alturaNegativa);
    }

    /**
     * PROPRIEDADE: Validação de valores zero
     * 
     * Garante que valores zero sejam rejeitados adequadamente.
     */
    @Property
    void validacaoDeveRejeitarZero() {
        // PROPRIEDADE: Valores zero devem ser rejeitados
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(0.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Peso deve ser maior que zero");
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(70.0, 0.0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Altura deve ser maior que zero");
        
        System.out.println("✅ Validação zero → Rejeitados corretamente");
    }

    /**
     * PROPRIEDADE: Simetria matemática
     * 
     * Garante que o IMC seja calculado de forma consistente
     * com a fórmula matemática padrão.
     */
    @Property
    void imcDeveSerSimetrico(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        
        // Calcular IMC usando a fórmula matemática diretamente
        double imc2 = peso / (altura * altura);
        
        // PROPRIEDADE: Ambos os cálculos devem ser iguais
        assertThat(imc1).isCloseTo(imc2, within(0.0001));
        
        System.out.printf("✅ Simetria matemática - Peso: %.2f kg, Altura: %.2f m → IMC método: %.6f, IMC fórmula: %.6f kg/m²%n", 
            peso, altura, imc1, imc2);
    }

    /**
     * PROPRIEDADE: Robustez com valores extremos
     * 
     * Garante que o sistema seja robusto mesmo com valores
     * próximos aos limites definidos.
     */
    @Property
    void robustezComValoresExtremos(
            @ForAll @DoubleRange(min = 0.01, max = 1000.0) double peso,
            @ForAll @DoubleRange(min = 0.01, max = 10.0) double altura) {
        
        try {
            double imc = CalculoIMC.calcularIMC(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            // Se chegou até aqui, verificar propriedades básicas
            assertThat(imc).isFinite();
            assertThat(imc).isNotNaN();
            assertThat(classificacao).isNotNull();
            
            System.out.printf("✅ Robustez - Peso: %.2f kg, Altura: %.2f m → IMC: %.2f kg/m² → %s%n", 
                peso, altura, imc, classificacao);
            
        } catch (IllegalArgumentException e) {
            // Esperado para valores inválidos
            assertThat(e.getMessage()).isNotNull();
            System.out.printf("✅ Validação robustez - Peso: %.2f kg, Altura: %.2f m → Rejeitado: %s%n", 
                peso, altura, e.getMessage());
        }
    }
}
