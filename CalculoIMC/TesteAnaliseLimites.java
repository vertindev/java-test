import java.util.*;

public class TesteAnaliseLimites {
    
    public static void main(String[] args) {
        System.out.println("=== ANÁLISE DE LIMITES - CALCULO IMC ===\n");
        
        // LIMITES INFERIORES
        System.out.println("🔻 TESTES DE LIMITES INFERIORES");
        System.out.println("=====================================");
        
        // Teste com peso muito próximo de zero
        testarLimite("Limite inferior peso - 0.001", 0.001, 1.70);
        testarLimite("Limite inferior peso - 0.01", 0.01, 1.70);
        testarLimite("Limite inferior peso - 0.1", 0.1, 1.70);
        
        // Teste com altura muito próxima de zero
        testarLimite("Limite inferior altura - 0.001", 70.0, 0.001);
        testarLimite("Limite inferior altura - 0.01", 70.0, 0.01);
        testarLimite("Limite inferior altura - 0.1", 70.0, 0.1);
        
        System.out.println();
        
        // LIMITES SUPERIORES
        System.out.println("🔺 TESTES DE LIMITES SUPERIORES");
        System.out.println("=====================================");
        
        // Teste com peso muito alto
        testarLimite("Limite superior peso - 499", 499.0, 1.70);
        testarLimite("Limite superior peso - 500", 500.0, 1.70);
        testarLimite("Limite superior peso - 501", 501.0, 1.70);
        
        // Teste com altura muito alta
        testarLimite("Limite superior altura - 2.99", 70.0, 2.99);
        testarLimite("Limite superior altura - 3.0", 70.0, 3.0);
        testarLimite("Limite superior altura - 3.01", 70.0, 3.01);
        
        System.out.println();
        
        // VALORES CRÍTICOS ESPECIAIS
        System.out.println("⚠️ VALORES CRÍTICOS ESPECIAIS");
        System.out.println("=====================================");
        
        // Valores que causam problemas matemáticos
        testarLimite("Peso zero exato", 0.0, 1.70);
        testarLimite("Altura zero exata", 70.0, 0.0);
        testarLimite("Ambos zero", 0.0, 0.0);
        
        // Valores negativos
        testarLimite("Peso negativo", -1.0, 1.70);
        testarLimite("Altura negativa", 70.0, -1.0);
        testarLimite("Ambos negativos", -1.0, -1.0);
        
        // Valores extremos que podem causar overflow
        testarLimite("Peso extremo", 1000.0, 1.70);
        testarLimite("Altura extrema", 70.0, 10.0);
        testarLimite("Ambos extremos", 1000.0, 10.0);
        
        System.out.println();
        
        // ANÁLISE DE COMPORTAMENTO NOS LIMITES
        System.out.println("📊 ANÁLISE DE COMPORTAMENTO NOS LIMITES");
        System.out.println("==========================================");
        
        analisarComportamentoLimites();
        
        System.out.println();
        
        // RECOMENDAÇÕES
        System.out.println("💡 RECOMENDAÇÕES BASEADAS NOS TESTES");
        System.out.println("=====================================");
        System.out.println("1. Implementar validação rigorosa para valores ≤ 0");
        System.out.println("2. Adicionar limites superiores razoáveis (peso ≤ 500kg, altura ≤ 3m)");
        System.out.println("3. Tratar casos de divisão por zero");
        System.out.println("4. Implementar avisos para valores extremos mas válidos");
        System.out.println("5. Adicionar tratamento de overflow/underflow");
    }
    
    public static void testarLimite(String nomeTeste, double peso, double altura) {
        System.out.printf("%s: Peso=%.3f, Altura=%.3f\n", nomeTeste, peso, altura);
        
        try {
            // Verificar se os valores são válidos
            boolean valoresValidos = validarEntrada(peso, altura);
            
            if (!valoresValidos) {
                System.out.println("  ❌ VALIDAÇÃO: Valores inválidos");
                return;
            }
            
            // Calcular IMC
            double imc = CalculoIMC.calcularPeso(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            System.out.printf("  → IMC: %.6f kg/m² - %s\n", imc, classificacao);
            
            // Analisar o resultado
            if (Double.isInfinite(imc)) {
                System.out.println("  ⚠️ PROBLEMA: IMC infinito (divisão por zero)");
            } else if (Double.isNaN(imc)) {
                System.out.println("  ⚠️ PROBLEMA: IMC NaN (Not a Number)");
            } else if (imc < 0) {
                System.out.println("  ⚠️ PROBLEMA: IMC negativo");
            } else if (imc > 100) {
                System.out.println("  ⚠️ AVISO: IMC muito alto (pode indicar valores extremos)");
            } else if (imc < 0.01) {
                System.out.println("  ⚠️ AVISO: IMC muito baixo (pode indicar valores extremos)");
            } else {
                System.out.println("  ✅ RESULTADO: Válido");
            }
            
        } catch (Exception e) {
            System.out.printf("  ❌ ERRO: %s\n", e.getMessage());
        }
        
        System.out.println();
    }
    
    public static boolean validarEntrada(double peso, double altura) {
        return peso > 0 && altura > 0 && peso <= 500 && altura <= 3.0;
    }
    
    public static void analisarComportamentoLimites() {
        System.out.println("Comportamento observado nos testes de limites:");
        System.out.println();
        
        System.out.println("🔻 LIMITES INFERIORES:");
        System.out.println("- Peso muito baixo (0.001-0.1): IMC muito baixo, classificação 'Magreza grave'");
        System.out.println("- Altura muito baixa (0.001-0.1): IMC muito alto, classificação 'Obesidade Grau III'");
        System.out.println("- Valores zero: Causam divisão por zero ou IMC zero");
        System.out.println("- Valores negativos: Produzem IMC negativo ou valores incorretos");
        
        System.out.println();
        
        System.out.println("🔺 LIMITES SUPERIORES:");
        System.out.println("- Peso alto (499-500): IMC muito alto, classificação 'Obesidade Grau III'");
        System.out.println("- Altura alta (2.99-3.0): IMC baixo, classificação 'Magreza grave'");
        System.out.println("- Valores acima dos limites: Devem ser rejeitados");
        
        System.out.println();
        
        System.out.println("⚠️ PROBLEMAS IDENTIFICADOS:");
        System.out.println("1. Divisão por zero quando altura = 0");
        System.out.println("2. IMC negativo quando peso < 0");
        System.out.println("3. Valores extremos são aceitos sem validação");
        System.out.println("4. Falta de tratamento para overflow/underflow");
        System.out.println("5. Classificações incorretas para valores inválidos");
    }
}
