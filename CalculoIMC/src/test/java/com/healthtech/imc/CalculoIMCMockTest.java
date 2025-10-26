package com.healthtech.imc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Testes unitários com mocks usando Mockito
 * Demonstra como isolar dependências e testar comportamentos específicos
 */
public class CalculoIMCMockTest {

    @Mock
    private CalculoIMCService mockIMCService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Teste com mock do serviço de IMC
     */
    @Test
    void testCalculoIMCComMock() {
        // Configurar o mock
        when(mockIMCService.calcularIMC(80.0, 1.80)).thenReturn(24.69);
        when(mockIMCService.classificarIMC(24.69)).thenReturn("Saudável");

        // Executar o teste
        double imc = mockIMCService.calcularIMC(80.0, 1.80);
        String classificacao = mockIMCService.classificarIMC(imc);

        // Verificar resultados
        assertThat(imc).isEqualTo(24.69);
        assertThat(classificacao).isEqualTo("Saudável");

        // Verificar se os métodos foram chamados
        verify(mockIMCService).calcularIMC(80.0, 1.80);
        verify(mockIMCService).classificarIMC(24.69);
    }

    /**
     * Teste com mock simulando exceção
     */
    @Test
    void testCalculoIMCComMockExcecao() {
        // Configurar o mock para lançar exceção
        when(mockIMCService.calcularIMC(-10.0, 1.70))
            .thenThrow(new IllegalArgumentException("Peso deve ser maior que zero"));

        // Verificar se a exceção é lançada
        assertThatThrownBy(() -> mockIMCService.calcularIMC(-10.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Peso deve ser maior que zero");

        // Verificar se o método foi chamado
        verify(mockIMCService).calcularIMC(-10.0, 1.70);
    }

    /**
     * Teste com mock para diferentes cenários
     */
    @Test
    void testCalculoIMCComMockDiferentesCenarios() {
        // Configurar diferentes retornos para diferentes entradas
        when(mockIMCService.calcularIMC(70.0, 1.75)).thenReturn(22.86);
        when(mockIMCService.calcularIMC(90.0, 1.80)).thenReturn(27.78);
        when(mockIMCService.calcularIMC(50.0, 1.60)).thenReturn(19.53);

        when(mockIMCService.classificarIMC(22.86)).thenReturn("Saudável");
        when(mockIMCService.classificarIMC(27.78)).thenReturn("Sobrepeso");
        when(mockIMCService.classificarIMC(19.53)).thenReturn("Saudável");

        // Testar diferentes cenários
        assertThat(mockIMCService.calcularIMC(70.0, 1.75)).isEqualTo(22.86);
        assertThat(mockIMCService.calcularIMC(90.0, 1.80)).isEqualTo(27.78);
        assertThat(mockIMCService.calcularIMC(50.0, 1.60)).isEqualTo(19.53);

        assertThat(mockIMCService.classificarIMC(22.86)).isEqualTo("Saudável");
        assertThat(mockIMCService.classificarIMC(27.78)).isEqualTo("Sobrepeso");
        assertThat(mockIMCService.classificarIMC(19.53)).isEqualTo("Saudável");

        // Verificar se todos os métodos foram chamados
        verify(mockIMCService, times(3)).calcularIMC(anyDouble(), anyDouble());
        verify(mockIMCService, times(3)).classificarIMC(anyDouble());
    }

    /**
     * Teste com mock para verificar comportamento de validação
     */
    @Test
    void testValidacaoComMock() {
        // Configurar mock para validação
        when(mockIMCService.validarEntrada(70.0, 1.75)).thenReturn(true);
        when(mockIMCService.validarEntrada(-10.0, 1.70)).thenReturn(false);
        when(mockIMCService.validarEntrada(70.0, 0.0)).thenReturn(false);

        // Testar validações
        assertThat(mockIMCService.validarEntrada(70.0, 1.75)).isTrue();
        assertThat(mockIMCService.validarEntrada(-10.0, 1.70)).isFalse();
        assertThat(mockIMCService.validarEntrada(70.0, 0.0)).isFalse();

        // Verificar se os métodos foram chamados
        verify(mockIMCService).validarEntrada(70.0, 1.75);
        verify(mockIMCService).validarEntrada(-10.0, 1.70);
        verify(mockIMCService).validarEntrada(70.0, 0.0);
    }

    /**
     * Teste com mock para verificar avisos de valores extremos
     */
    @Test
    void testAvisosValoresExtremosComMock() {
        // Configurar mock para avisos
        when(mockIMCService.verificarValoresExtremos(200.0, 1.80))
            .thenReturn("Aviso: Peso muito alto. Confirme se está correto.\n");
        when(mockIMCService.verificarValoresExtremos(70.0, 2.8))
            .thenReturn("Aviso: Altura muito alta. Confirme se está correto.\n");
        when(mockIMCService.verificarValoresExtremos(70.0, 1.75))
            .thenReturn("");

        // Testar avisos
        assertThat(mockIMCService.verificarValoresExtremos(200.0, 1.80))
            .contains("Peso muito alto");
        assertThat(mockIMCService.verificarValoresExtremos(70.0, 2.8))
            .contains("Altura muito alta");
        assertThat(mockIMCService.verificarValoresExtremos(70.0, 1.75))
            .isEmpty();

        // Verificar se os métodos foram chamados
        verify(mockIMCService).verificarValoresExtremos(200.0, 1.80);
        verify(mockIMCService).verificarValoresExtremos(70.0, 2.8);
        verify(mockIMCService).verificarValoresExtremos(70.0, 1.75);
    }

    /**
     * Teste com mock para verificar comportamento de exceções
     */
    @Test
    void testComportamentoExcecoesComMock() {
        // Configurar mock para diferentes tipos de exceção
        when(mockIMCService.calcularIMC(0.0, 1.70))
            .thenThrow(new IllegalArgumentException("Peso deve ser maior que zero"));
        when(mockIMCService.calcularIMC(70.0, 0.0))
            .thenThrow(new IllegalArgumentException("Altura deve ser maior que zero"));
        when(mockIMCService.calcularIMC(600.0, 1.70))
            .thenThrow(new IllegalArgumentException("Peso muito alto (máximo: 500.0 kg)"));

        // Testar diferentes exceções
        assertThatThrownBy(() -> mockIMCService.calcularIMC(0.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Peso deve ser maior que zero");

        assertThatThrownBy(() -> mockIMCService.calcularIMC(70.0, 0.0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Altura deve ser maior que zero");

        assertThatThrownBy(() -> mockIMCService.calcularIMC(600.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Peso muito alto (máximo: 500.0 kg)");

        // Verificar se todos os métodos foram chamados
        verify(mockIMCService, times(3)).calcularIMC(anyDouble(), anyDouble());
    }

    /**
     * Teste com mock para verificar comportamento de chamadas múltiplas
     */
    @Test
    void testComportamentoChamadasMultiplasComMock() {
        // Configurar mock para chamadas múltiplas
        when(mockIMCService.calcularIMC(70.0, 1.75))
            .thenReturn(22.86)
            .thenReturn(22.86)
            .thenReturn(22.86);

        // Fazer múltiplas chamadas
        double imc1 = mockIMCService.calcularIMC(70.0, 1.75);
        double imc2 = mockIMCService.calcularIMC(70.0, 1.75);
        double imc3 = mockIMCService.calcularIMC(70.0, 1.75);

        // Verificar resultados
        assertThat(imc1).isEqualTo(22.86);
        assertThat(imc2).isEqualTo(22.86);
        assertThat(imc3).isEqualTo(22.86);

        // Verificar se o método foi chamado 3 vezes
        verify(mockIMCService, times(3)).calcularIMC(70.0, 1.75);
    }

    /**
     * Teste com mock para verificar comportamento de argumentos
     */
    @Test
    void testComportamentoArgumentosComMock() {
        // Configurar mock para verificar argumentos
        when(mockIMCService.calcularIMC(anyDouble(), anyDouble())).thenReturn(25.0);

        // Fazer chamadas com diferentes argumentos
        mockIMCService.calcularIMC(70.0, 1.75);
        mockIMCService.calcularIMC(80.0, 1.80);
        mockIMCService.calcularIMC(90.0, 1.85);

        // Verificar se os métodos foram chamados com os argumentos corretos
        verify(mockIMCService).calcularIMC(70.0, 1.75);
        verify(mockIMCService).calcularIMC(80.0, 1.80);
        verify(mockIMCService).calcularIMC(90.0, 1.85);

        // Verificar se não houve chamadas com argumentos incorretos
        verify(mockIMCService, never()).calcularIMC(0.0, 1.75);
        verify(mockIMCService, never()).calcularIMC(70.0, 0.0);
    }
}

/**
 * Interface mock para o serviço de IMC
 * Simula dependências externas que poderiam existir em um sistema real
 */
interface CalculoIMCService {
    double calcularIMC(double peso, double altura);
    String classificarIMC(double imc);
    boolean validarEntrada(double peso, double altura);
    String verificarValoresExtremos(double peso, double altura);
}
