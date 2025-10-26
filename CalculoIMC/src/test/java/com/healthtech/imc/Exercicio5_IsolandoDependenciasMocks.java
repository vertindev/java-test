package com.healthtech.imc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

/**
 * EXERCÍCIO 5: Isolando Dependências com Mocks
 * 
 * Este exercício demonstra como usar Mockito para isolar dependências
 * e criar testes unitários que não dependem de fontes externas.
 * 
 * Mocks são objetos simulados que substituem dependências reais,
 * permitindo testar o comportamento isolado de uma classe.
 */
public class Exercicio5_IsolandoDependenciasMocks {

    @Mock
    private CalculoIMCService mockIMCService;

    @Mock
    private DatabaseService mockDatabaseService;

    @Mock
    private NotificationService mockNotificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * TESTE COM MOCK DO SERVIÇO DE IMC
     * 
     * Este teste demonstra como usar um mock para simular
     * o comportamento de um serviço de cálculo de IMC.
     */
    @Test
    void testCalculoIMCComMock() {
        // Configurar o mock para retornar valores específicos
        when(mockIMCService.calcularIMC(80.0, 1.80)).thenReturn(24.69);
        when(mockIMCService.classificarIMC(24.69)).thenReturn("Saudável");

        // Executar o teste usando o mock
        double imc = mockIMCService.calcularIMC(80.0, 1.80);
        String classificacao = mockIMCService.classificarIMC(imc);

        // Verificar se os resultados estão corretos
        assertThat(imc).isEqualTo(24.69);
        assertThat(classificacao).isEqualTo("Saudável");

        // Verificar se os métodos foram chamados
        verify(mockIMCService).calcularIMC(80.0, 1.80);
        verify(mockIMCService).classificarIMC(24.69);

        System.out.println("✅ Teste com mock do serviço de IMC passou");
    }

    /**
     * TESTE COM MOCK SIMULANDO EXCEÇÃO
     * 
     * Este teste demonstra como usar um mock para simular
     * exceções e testar o tratamento de erros.
     */
    @Test
    void testCalculoIMCComMockExcecao() {
        // Configurar o mock para lançar exceção
        when(mockIMCService.calcularIMC(-10.0, 1.70))
            .thenThrow(new IllegalArgumentException("Peso deve ser maior que zero"));

        // Verificar se a exceção é lançada corretamente
        assertThatThrownBy(() -> mockIMCService.calcularIMC(-10.0, 1.70))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Peso deve ser maior que zero");

        // Verificar se o método foi chamado
        verify(mockIMCService).calcularIMC(-10.0, 1.70);

        System.out.println("✅ Teste com mock simulando exceção passou");
    }

    /**
     * TESTE COM MOCK PARA DIFERENTES CENÁRIOS
     * 
     * Este teste demonstra como configurar um mock para
     * retornar diferentes valores para diferentes entradas.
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

        System.out.println("✅ Teste com mock para diferentes cenários passou");
    }

    /**
     * TESTE COM MOCK PARA VALIDAÇÃO
     * 
     * Este teste demonstra como usar um mock para testar
     * o comportamento de validação.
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

        System.out.println("✅ Teste com mock para validação passou");
    }

    /**
     * TESTE COM MOCK PARA AVISOS DE VALORES EXTREMOS
     * 
     * Este teste demonstra como usar um mock para testar
     * o comportamento de avisos.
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

        System.out.println("✅ Teste com mock para avisos passou");
    }

    /**
     * TESTE COM MOCK PARA COMPORTAMENTO DE EXCEÇÕES
     * 
     * Este teste demonstra como usar um mock para testar
     * diferentes tipos de exceções.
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

        System.out.println("✅ Teste com mock para exceções passou");
    }

    /**
     * TESTE COM MOCK PARA CHAMADAS MÚLTIPLAS
     * 
     * Este teste demonstra como usar um mock para testar
     * o comportamento de chamadas múltiplas.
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

        System.out.println("✅ Teste com mock para chamadas múltiplas passou");
    }

    /**
     * TESTE COM MOCK PARA VERIFICAÇÃO DE ARGUMENTOS
     * 
     * Este teste demonstra como usar um mock para verificar
     * se os argumentos corretos foram passados.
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

        System.out.println("✅ Teste com mock para verificação de argumentos passou");
    }

    /**
     * TESTE COM MOCK PARA INTEGRAÇÃO COM BANCO DE DADOS
     * 
     * Este teste demonstra como usar mocks para isolar
     * dependências de banco de dados.
     */
    @Test
    void testIntegracaoBancoDadosComMock() {
        // Configurar mock para banco de dados
        when(mockDatabaseService.salvarCalculoIMC(anyDouble(), anyDouble(), anyDouble()))
            .thenReturn(true);
        when(mockDatabaseService.buscarHistoricoIMC(anyString()))
            .thenReturn(java.util.Arrays.asList(22.86, 24.69, 26.12));

        // Testar integração com banco de dados
        boolean salvo = mockDatabaseService.salvarCalculoIMC(70.0, 1.75, 22.86);
        java.util.List<Double> historico = mockDatabaseService.buscarHistoricoIMC("usuario123");

        // Verificar resultados
        assertThat(salvo).isTrue();
        assertThat(historico).hasSize(3);
        assertThat(historico).contains(22.86, 24.69, 26.12);

        // Verificar se os métodos foram chamados
        verify(mockDatabaseService).salvarCalculoIMC(70.0, 1.75, 22.86);
        verify(mockDatabaseService).buscarHistoricoIMC("usuario123");

        System.out.println("✅ Teste com mock para integração com banco de dados passou");
    }

    /**
     * TESTE COM MOCK PARA SERVIÇO DE NOTIFICAÇÃO
     * 
     * Este teste demonstra como usar mocks para isolar
     * dependências de serviços externos.
     */
    @Test
    void testServicoNotificacaoComMock() {
        // Configurar mock para serviço de notificação
        when(mockNotificationService.enviarNotificacao(anyString(), anyString()))
            .thenReturn(true);
        when(mockNotificationService.enviarAlerta(anyString()))
            .thenReturn(true);

        // Testar serviço de notificação
        boolean notificacaoEnviada = mockNotificationService.enviarNotificacao(
            "usuario@email.com", "Seu IMC foi calculado: 22.86 kg/m²");
        boolean alertaEnviado = mockNotificationService.enviarAlerta(
            "IMC muito alto detectado: 35.2 kg/m²");

        // Verificar resultados
        assertThat(notificacaoEnviada).isTrue();
        assertThat(alertaEnviado).isTrue();

        // Verificar se os métodos foram chamados
        verify(mockNotificationService).enviarNotificacao("usuario@email.com", "Seu IMC foi calculado: 22.86 kg/m²");
        verify(mockNotificationService).enviarAlerta("IMC muito alto detectado: 35.2 kg/m²");

        System.out.println("✅ Teste com mock para serviço de notificação passou");
    }
}

/**
 * INTERFACES MOCK PARA SIMULAR DEPENDÊNCIAS EXTERNAS
 * 
 * Estas interfaces simulam dependências que poderiam existir
 * em um sistema real de cálculo de IMC.
 */

/**
 * Interface para serviço de cálculo de IMC
 */
interface CalculoIMCService {
    double calcularIMC(double peso, double altura);
    String classificarIMC(double imc);
    boolean validarEntrada(double peso, double altura);
    String verificarValoresExtremos(double peso, double altura);
}

/**
 * Interface para serviço de banco de dados
 */
interface DatabaseService {
    boolean salvarCalculoIMC(double peso, double altura, double imc);
    java.util.List<Double> buscarHistoricoIMC(String usuario);
    boolean atualizarPerfilUsuario(String usuario, double peso, double altura);
}

/**
 * Interface para serviço de notificação
 */
interface NotificationService {
    boolean enviarNotificacao(String email, String mensagem);
    boolean enviarAlerta(String mensagem);
    boolean enviarRelatorio(String usuario, String relatorio);
}
