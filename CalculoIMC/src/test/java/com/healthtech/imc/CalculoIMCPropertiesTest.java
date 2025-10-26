package com.healthtech.imc;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;

/**
 * Testes baseados em propriedades usando Jqwik
 * Estes testes verificam propriedades matemáticas do cálculo de IMC
 */
public class CalculoIMCPropertiesTest {

    /**
     * Propriedade: IMC nunca deve ser negativo para valores positivos válidos
     */
    @Property
    void imcNuncaDeveSerNegativo(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        assertThat(imc).isGreaterThanOrEqualTo(0);
    }

    /**
     * Propriedade: IMC deve ser finito para valores válidos
     */
    @Property
    void imcDeveSerFinito(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        
        assertThat(imc).isFinite();
        assertThat(imc).isNotNaN();
    }

    /**
     * Propriedade: IMC deve aumentar quando o peso aumenta (altura constante)
     */
    @Property
    void imcAumentaComPeso(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso1,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        Assume.that(peso1 < 500.0); // Garantir que peso2 será válido
        
        double peso2 = peso1 + 1.0; // Incrementar peso
        double imc1 = CalculoIMC.calcularIMC(peso1, altura);
        double imc2 = CalculoIMC.calcularIMC(peso2, altura);
        
        assertThat(imc2).isGreaterThan(imc1);
    }

    /**
     * Propriedade: IMC deve diminuir quando a altura aumenta (peso constante)
     */
    @Property
    void imcDiminuiComAltura(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura1) {
        
        Assume.that(altura1 < 3.0); // Garantir que altura2 será válida
        
        double altura2 = altura1 + 0.1; // Incrementar altura
        double imc1 = CalculoIMC.calcularIMC(peso, altura1);
        double imc2 = CalculoIMC.calcularIMC(peso, altura2);
        
        assertThat(imc2).isLessThan(imc1);
    }

    /**
     * Propriedade: Classificação deve ser consistente com o IMC
     */
    @Property
    void classificacaoDeveSerConsistente(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc = CalculoIMC.calcularIMC(peso, altura);
        String classificacao = CalculoIMC.classificarIMC(imc);
        
        // Verificar se a classificação não é nula ou vazia
        assertThat(classificacao).isNotNull();
        assertThat(classificacao).isNotEmpty();
        
        // Verificar se a classificação está entre as opções válidas
        assertThat(classificacao).isIn(
            "Magreza grave", "Magreza moderada", "Magreza leve",
            "Saudável", "Sobrepeso", "Obesidade Grau I",
            "Obesidade Grau II", "Obesidade Grau III"
        );
    }

    /**
     * Propriedade: Validação deve rejeitar valores inválidos
     */
    @Property
    void validacaoDeveRejeitarValoresInvalidos(
            @ForAll @Negative double pesoNegativo,
            @ForAll @Negative double alturaNegativa) {
        
        // Valores negativos devem ser rejeitados
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(pesoNegativo, 1.70))
            .isInstanceOf(IllegalArgumentException.class);
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(70.0, alturaNegativa))
            .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Propriedade: Validação deve rejeitar valores zero
     */
    @Property
    void validacaoDeveRejeitarZero() {
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(0.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class);
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(70.0, 0.0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Propriedade: Validação deve rejeitar valores muito altos
     */
    @Property
    void validacaoDeveRejeitarValoresMuitoAltos(
            @ForAll @DoubleRange(min = 500.1, max = 1000.0) double pesoAlto,
            @ForAll @DoubleRange(min = 3.1, max = 10.0) double alturaAlta) {
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(pesoAlto, 1.70))
            .isInstanceOf(IllegalArgumentException.class);
        
        assertThatThrownBy(() -> CalculoIMC.calcularIMC(70.0, alturaAlta))
            .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Propriedade: IMC deve ser simétrico em relação à proporção peso/altura²
     */
    @Property
    void imcDeveSerSimetrico(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        double imc1 = CalculoIMC.calcularIMC(peso, altura);
        double imc2 = CalculoIMC.calcularIMC(peso * 2, altura * Math.sqrt(2));
        
        // IMC deve ser igual quando a proporção peso/altura² é mantida
        assertThat(imc1).isCloseTo(imc2, within(0.01));
    }

    /**
     * Propriedade: Validação de entrada deve ser consistente
     */
    @Property
    void validacaoEntradaDeveSerConsistente(
            @ForAll @Positive @DoubleRange(min = 0.1, max = 500.0) double peso,
            @ForAll @Positive @DoubleRange(min = 0.5, max = 3.0) double altura) {
        
        boolean isValid = CalculoIMC.validarEntrada(peso, altura);
        
        if (isValid) {
            // Se válido, deve conseguir calcular sem exceção
            assertThatCode(() -> CalculoIMC.calcularIMC(peso, altura))
                .doesNotThrowAnyException();
        } else {
            // Se inválido, deve lançar exceção
            assertThatThrownBy(() -> CalculoIMC.calcularIMC(peso, altura))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
