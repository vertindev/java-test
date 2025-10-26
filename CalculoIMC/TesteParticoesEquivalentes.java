import java.util.*;

public class TesteParticoesEquivalentes {
    
    public static void main(String[] args) {
        System.out.println("=== TESTES COM PARTIÇÕES EQUIVALENTES ===\n");
        
        // PARTIÇÃO 1: VALORES VÁLIDOS
        System.out.println("📊 PARTIÇÃO 1: VALORES VÁLIDOS");
        System.out.println("----------------------------------------");
        
        // Casos de teste para valores válidos normais
        testarCaso("Caso 1.1 - Valores normais", 70.0, 1.75, true);
        testarCaso("Caso 1.2 - Valores normais", 60.0, 1.65, true);
        testarCaso("Caso 1.3 - Valores normais", 80.0, 1.80, true);
        
        // Casos de teste para valores válidos limítrofes
        testarCaso("Caso 1.4 - Limite inferior peso", 0.1, 1.70, true);
        testarCaso("Caso 1.5 - Limite inferior altura", 70.0, 0.5, true);
        testarCaso("Caso 1.6 - Limite superior peso", 500.0, 1.70, true);
        testarCaso("Caso 1.7 - Limite superior altura", 70.0, 3.0, true);
        
        System.out.println();
        
        // PARTIÇÃO 2: VALORES INVÁLIDOS
        System.out.println("❌ PARTIÇÃO 2: VALORES INVÁLIDOS");
        System.out.println("----------------------------------------");
        
        // Casos de teste para valores inválidos - zero
        testarCaso("Caso 2.1 - Peso zero", 0.0, 1.70, false);
        testarCaso("Caso 2.2 - Altura zero", 70.0, 0.0, false);
        testarCaso("Caso 2.3 - Ambos zero", 0.0, 0.0, false);
        
        // Casos de teste para valores inválidos - negativos
        testarCaso("Caso 2.4 - Peso negativo", -10.0, 1.70, false);
        testarCaso("Caso 2.5 - Altura negativa", 70.0, -1.70, false);
        testarCaso("Caso 2.6 - Ambos negativos", -10.0, -1.70, false);
        
        // Casos de teste para valores inválidos - muito altos
        testarCaso("Caso 2.7 - Peso muito alto", 1000.0, 1.70, false);
        testarCaso("Caso 2.8 - Altura muito alta", 70.0, 5.0, false);
        
        System.out.println();
        
        // PARTIÇÃO 3: VALORES LIMÍTROFES
        System.out.println("⚠️ PARTIÇÃO 3: VALORES LIMÍTROFES");
        System.out.println("----------------------------------------");
        
        // Casos de teste para valores limítrofes - muito próximos de zero
        testarCaso("Caso 3.1 - Peso muito baixo", 0.01, 1.70, true);
        testarCaso("Caso 3.2 - Altura muito baixa", 70.0, 0.01, true);
        
        // Casos de teste para valores limítrofes - muito altos mas válidos
        testarCaso("Caso 3.3 - Peso alto mas válido", 499.9, 1.70, true);
        testarCaso("Caso 3.4 - Altura alta mas válida", 70.0, 2.99, true);
        
        // Casos de teste para valores limítrofes - exatamente nos limites
        testarCaso("Caso 3.5 - Exatamente no limite inferior peso", 0.1, 1.70, true);
        testarCaso("Caso 3.6 - Exatamente no limite inferior altura", 70.0, 0.5, true);
        testarCaso("Caso 3.7 - Exatamente no limite superior peso", 500.0, 1.70, true);
        testarCaso("Caso 3.8 - Exatamente no limite superior altura", 70.0, 3.0, true);
        
        System.out.println();
        
        // RESUMO DOS RESULTADOS
        System.out.println("📋 RESUMO DOS RESULTADOS");
        System.out.println("========================");
        System.out.println("✅ Casos que deveriam PASSAR: Valores válidos e limítrofes");
        System.out.println("❌ Casos que deveriam FALHAR: Valores inválidos (zero, negativos, muito altos)");
        System.out.println("⚠️ Casos que precisam de AVISO: Valores extremos mas válidos");
    }
    
    public static void testarCaso(String nomeCaso, double peso, double altura, boolean deveriaPassar) {
        System.out.printf("%s: Peso=%.2f, Altura=%.2f\n", nomeCaso, peso, altura);
        
        try {
            // Verificar se os valores são válidos antes do cálculo
            boolean valoresValidos = validarEntrada(peso, altura);
            
            if (valoresValidos) {
                double imc = CalculoIMC.calcularPeso(peso, altura);
                String classificacao = CalculoIMC.classificarIMC(imc);
                
                System.out.printf("  → IMC: %.2f kg/m² - %s\n", imc, classificacao);
                
                // Verificar se o resultado é válido
                if (Double.isFinite(imc) && imc >= 0) {
                    System.out.println("  ✅ RESULTADO: Válido");
                } else {
                    System.out.println("  ❌ RESULTADO: Inválido (IMC infinito ou negativo)");
                }
            } else {
                System.out.println("  ❌ ENTRADA: Valores inválidos detectados");
            }
            
        } catch (Exception e) {
            System.out.printf("  ❌ ERRO: %s\n", e.getMessage());
        }
        
        System.out.println();
    }
    
    public static boolean validarEntrada(double peso, double altura) {
        // Validação básica - valores devem ser positivos e dentro de faixas razoáveis
        return peso > 0 && altura > 0 && peso <= 500 && altura <= 3.0;
    }
}
