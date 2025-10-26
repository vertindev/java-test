# CONCEITO DE TESTES BASEADOS EM PROPRIEDADES

## HealthTech Solutions - Quality Intelligence Team

---

## O QUE SÃO TESTES BASEADOS EM PROPRIEDADES?

Os testes baseados em propriedades são uma abordagem de teste que foca em propriedades invariantes que o código deve sempre satisfazer, independentemente dos dados de entrada específicos.

### DIFERENÇA DOS TESTES TRADICIONAIS

**Testes Tradicionais:**

```java
@Test
void testCalculoIMC() {
    double imc = CalculoIMC.calcularIMC(70.0, 1.75);
    assertEquals(22.86, imc, 0.01);
}
```

- Testam casos específicos
- Dados fixos definidos pelo desenvolvedor
- Cobertura limitada aos casos pensados

**Testes Baseados em Propriedades:**

```java
@Property
void imcNuncaDeveSerNegativo(@ForAll @Positive double peso,
                             @ForAll @Positive double altura) {
    double imc = CalculoIMC.calcularIMC(peso, altura);
    assertThat(imc).isGreaterThanOrEqualTo(0);
}
```

- Testam propriedades matemáticas
- Dados gerados automaticamente
- Cobertura de milhares de casos

---

## VANTAGENS PRINCIPAIS

### 1. Geração Automática de Dados

- O framework gera automaticamente milhares de casos de teste
- Não é necessário escrever casos específicos
- Cobertura muito maior com menos código

### 2. Identificação de Casos Inesperados

- Descobre bugs que não foram considerados
- Testa cenários que humanos não pensariam
- Encontra problemas de edge cases automaticamente

### 3. Maior Cobertura com Menos Código

- Uma propriedade testa milhares de casos
- Menos manutenção de código de teste
- Propriedades são mais estáveis que casos específicos

### 4. Validação de Propriedades Matemáticas

- Verifica invariantes matemáticas
- Garante consistência do comportamento
- Valida propriedades de monotonicidade, simetria, etc.

---

## EXEMPLO PRÁTICO PARA CÁLCULO DE IMC

### Propriedade: IMC Nunca Deve Ser Negativo

```java
@Property
void imcNuncaDeveSerNegativo(@ForAll @Positive double peso,
                             @ForAll @Positive double altura) {
    double imc = CalculoIMC.calcularIMC(peso, altura);
    assertThat(imc).isGreaterThanOrEqualTo(0);
}
```

**O que esta propriedade testa:**

- Para qualquer peso positivo e altura positiva
- O IMC calculado nunca será negativo
- Testa automaticamente milhares de combinações

**Por que é importante:**

- Garante que a fórmula matemática está correta
- Detecta problemas de implementação
- Valida o comportamento em casos extremos

---

## OUTROS EXEMPLOS DE PROPRIEDADES PARA IMC

### Propriedade 1: Monotonicidade

```java
@Property
void imcAumentaComPeso(@ForAll @Positive double peso1,
                       @ForAll @Positive double altura) {
    double peso2 = peso1 + 1.0;
    double imc1 = CalculoIMC.calcularIMC(peso1, altura);
    double imc2 = CalculoIMC.calcularIMC(peso2, altura);
    assertThat(imc2).isGreaterThan(imc1);
}
```

### Propriedade 2: Consistência da Classificação

```java
@Property
void classificacaoDeveSerConsistente(@ForAll @Positive double peso,
                                     @ForAll @Positive double altura) {
    double imc = CalculoIMC.calcularIMC(peso, altura);
    String classificacao = CalculoIMC.classificarIMC(imc);
    assertThat(classificacao).isIn(
        "Magreza grave", "Magreza moderada", "Magreza leve",
        "Saudável", "Sobrepeso", "Obesidade Grau I",
        "Obesidade Grau II", "Obesidade Grau III"
    );
}
```

### Propriedade 3: IMC Deve Ser Finito

```java
@Property
void imcDeveSerFinito(@ForAll @Positive double peso,
                       @ForAll @Positive double altura) {
    double imc = CalculoIMC.calcularIMC(peso, altura);
    assertThat(imc).isFinite();
    assertThat(imc).isNotNaN();
}
```

---

## COMO FUNCIONA O JQWIK

1. **Geração de Dados**: O Jqwik gera automaticamente valores para os parâmetros
2. **Execução da Propriedade**: Executa o código com os dados gerados
3. **Verificação**: Verifica se a propriedade é satisfeita
4. **Contraprovação**: Se falhar, encontra o menor caso que quebra a propriedade

---

## COMPARAÇÃO: TRADICIONAL vs PROPRIEDADES

| Aspecto                  | Testes Tradicionais          | Testes Baseados em Propriedades |
| ------------------------ | ---------------------------- | ------------------------------- |
| Cobertura                | Limitada a casos específicos | Milhares de casos automáticos   |
| Manutenção               | Alta (muitos testes)         | Baixa (poucas propriedades)     |
| Descoberta de Bugs       | Dependente do desenvolvedor  | Automática                      |
| Casos Extremos           | Raramente testados           | Sempre testados                 |
| Propriedades Matemáticas | Difícil de testar            | Fácil de validar                |
| Tempo de Desenvolvimento | Alto                         | Baixo                           |

---

## QUANDO USAR CADA ABORDAGEM

### Use Testes Tradicionais para:

- Casos de uso específicos do negócio
- Fluxos de usuário complexos
- Integração com sistemas externos
- Validação de regras de negócio específicas

### Use Testes Baseados em Propriedades para:

- Validação de propriedades matemáticas
- Teste de algoritmos complexos
- Validação de invariantes
- Descoberta de bugs ocultos

---

## CONCLUSÃO

Os testes baseados em propriedades representam uma evolução significativa na garantia de qualidade de software. Eles permitem:

- Descoberta automática de bugs ocultos
- Validação robusta de propriedades matemáticas
- Maior cobertura com menos código
- Redução de manutenção de testes

Para o cálculo de IMC, essas propriedades garantem que o sistema sempre produza resultados matematicamente corretos e consistentes, independentemente dos valores de entrada.

---

Este conceito será implementado nos próximos exercícios com exemplos práticos usando Jqwik.
