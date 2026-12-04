import java.util.*;

/**
 * A3 - UC Algoritmos e Programação | Desafio HR Path (SAP SuccessFactors)
 * Autores: Henrique de Paula e Nicollas Nogueira
 * Nicollas Nogueira Fernandes - RA: 1252625635
 *
 * Algoritmo que APOIA a escolha dos módulos do SAP SuccessFactors para um cenário
 * de RH. Em vez de "chutar" módulos, o programa transforma o diagnóstico do cliente
 * em números e aplica regras explícitas e auditáveis.
 *
 * Etapas do algoritmo:
 *   1) ENTRADA     : severidade (0 a 5) de cada dor de RH + nº de colaboradores
 *   2) AFINIDADE   : para cada módulo, mede o quanto ele resolve as dores mais graves (0 a 100)
 *   3) AJUSTE      : módulos que só se pagam em escala são penalizados em empresas pequenas
 *   4) CLASSIFICAÇÃO: RECOMENDADO (>= 65) | OPCIONAL (>= 50) | NÃO PRIORITÁRIO
 *   5) DEPENDÊNCIAS: se um módulo recomendado depende de outro, o outro entra "por dependência"
 *   6) ONDAS       : define a ordem de implantação (onda 1, 2, 3)
 *   7) VALIDAÇÃO   : confere invariantes (ex.: nenhum módulo sem seus pré-requisitos)
 *
 * Compilar: javac -encoding UTF-8 SelecaoModulosSuccessFactors.java
 * Executar: java -Dfile.encoding=UTF-8 SelecaoModulosSuccessFactors
 */
public class SelecaoModulosSuccessFactors {

    // ------------------------------------------------------------------
    // Parâmetros do modelo (fáceis de ajustar e de justificar para a banca)
    // ------------------------------------------------------------------
    static final double LIMITE_RECOMENDADO = 65.0;
    static final double LIMITE_OPCIONAL = 50.0;
    static final double LIMITE_ONDA_1 = 78.0;      // quick wins: alta afinidade e baixa complexidade
    static final int COMPLEXIDADE_MAX_ONDA_1 = 3;
    static final double FATOR_ESCALA = 0.70;       // penalidade quando a empresa é pequena para o módulo
    static final int SEVERIDADE_MAXIMA = 5;

    // ------------------------------------------------------------------
    // Modelo de dados
    // ------------------------------------------------------------------
    static class Necessidade {
        final String id;
        final String descricao;

        Necessidade(String id, String descricao) {
            this.id = id;
            this.descricao = descricao;
        }
    }

    static class Modulo {
        final String nome;
        final int complexidade;            // 1 (simples) a 5 (muito complexo)
        final int minColaboradores;        // abaixo disso o módulo perde atratividade
        final boolean exigeDadosLimpos;    // analytics/IA só geram valor sobre dados confiáveis
        final boolean fundacao;            // núcleo do sistema: sempre vem primeiro
        final Map<String, Double> cobertura = new LinkedHashMap<>(); // dor -> quanto o módulo resolve (0 a 1)
        final List<String> dependencias = new ArrayList<>();

        Modulo(String nome, int complexidade, int minColaboradores, boolean exigeDadosLimpos, boolean fundacao) {
            this.nome = nome;
            this.complexidade = complexidade;
            this.minColaboradores = minColaboradores;
            this.exigeDadosLimpos = exigeDadosLimpos;
            this.fundacao = fundacao;
        }

        Modulo resolve(String idNecessidade, double grau) {
            cobertura.put(idNecessidade, grau);
            return this;
        }

        Modulo depende(String... nomes) {
            dependencias.addAll(Arrays.asList(nomes));
            return this;
        }
    }

    static class Resultado {
        final Modulo modulo;
        double afinidade;      // 0 a 100
        boolean penalizadoPorEscala;
        String classe;         // RECOMENDADO | OPCIONAL | NAO PRIORITARIO | POR DEPENDENCIA
        int onda;              // 0 = fora do escopo inicial
        String justificativa;

        Resultado(Modulo modulo) {
            this.modulo = modulo;
        }
    }

    // ------------------------------------------------------------------
    // Catálogo de dores de RH (as "perguntas" que o algoritmo faz ao cenário)
    // ------------------------------------------------------------------
    static List<Necessidade> catalogoNecessidades() {
        List<Necessidade> n = new ArrayList<>();
        n.add(new Necessidade("N01", "Cadastro de colaboradores descentralizado e desatualizado"));
        n.add(new Necessidade("N02", "Processos manuais no ciclo de vida (admissão, mudança, desligamento)"));
        n.add(new Necessidade("N03", "Operação em várias localidades / regras locais diferentes"));
        n.add(new Necessidade("N04", "Recrutamento e seleção sem padronização"));
        n.add(new Necessidade("N05", "Onboarding inconsistente"));
        n.add(new Necessidade("N06", "Controle manual de férias e ausências"));
        n.add(new Necessidade("N07", "Avaliação de desempenho e metas sem padrão"));
        n.add(new Necessidade("N08", "Falta de indicadores e visão consolidada de RH (people analytics)"));
        n.add(new Necessidade("N09", "Capacitação sem trilhas e sem registro"));
        n.add(new Necessidade("N10", "Sem plano de sucessão e retenção de talentos"));
        n.add(new Necessidade("N11", "Remuneração, reajustes e bônus em planilhas"));
        n.add(new Necessidade("N12", "Folha de pagamento sem integração ao cadastro"));
        n.add(new Necessidade("N13", "Baixa adoção digital e alto volume de dúvidas ao RH (self-service)"));
        n.add(new Necessidade("N14", "Controle de jornada / ponto manual"));
        return n;
    }

    // ------------------------------------------------------------------
    // Catálogo de módulos e o quanto cada um resolve cada dor (matriz de cobertura)
    // ------------------------------------------------------------------
    static List<Modulo> catalogoModulos() {
        List<Modulo> m = new ArrayList<>();
        m.add(new Modulo("Employee Central (Core HR)", 4, 0, false, true)
                .resolve("N01", 1.0).resolve("N02", 1.0).resolve("N03", 0.8).resolve("N13", 0.5).resolve("N06", 0.2));
        m.add(new Modulo("Employee Central Payroll", 5, 0, false, false)
                .resolve("N12", 1.0).resolve("N03", 0.5).resolve("N14", 0.3).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Recruiting Management", 3, 0, false, false)
                .resolve("N04", 1.0).resolve("N02", 0.3).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Onboarding 2.0", 2, 0, false, false)
                .resolve("N05", 1.0).resolve("N02", 0.6).resolve("N01", 0.3).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Time Off", 2, 0, false, false)
                .resolve("N06", 1.0).resolve("N03", 0.5).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Time Tracking", 3, 0, false, false)
                .resolve("N14", 1.0).resolve("N03", 0.4).depende("Employee Central (Core HR)", "Time Off"));
        m.add(new Modulo("Performance & Goals", 3, 0, false, false)
                .resolve("N07", 1.0).resolve("N09", 0.3).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Learning", 4, 500, false, false)
                .resolve("N09", 1.0).resolve("N07", 0.2).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Succession & Development", 3, 300, false, false)
                .resolve("N10", 1.0).resolve("N09", 0.5).resolve("N07", 0.4)
                .depende("Employee Central (Core HR)", "Performance & Goals"));
        m.add(new Modulo("Compensation", 3, 0, false, false)
                .resolve("N11", 1.0).resolve("N10", 0.2).depende("Employee Central (Core HR)"));
        m.add(new Modulo("People Analytics / Workforce Analytics", 3, 500, true, false)
                .resolve("N08", 1.0).resolve("N03", 0.2).resolve("N10", 0.2).depende("Employee Central (Core HR)"));
        m.add(new Modulo("Joule (assistente de IA)", 2, 0, true, false)
                .resolve("N13", 1.0).resolve("N08", 0.4).resolve("N01", 0.2).resolve("N05", 0.2)
                .depende("Employee Central (Core HR)"));
        return m;
    }

    // ------------------------------------------------------------------
    // Passo 2 e 3: afinidade = quanto das dores GRAVES o módulo resolve (0 a 100)
    //   afinidade = 100 * soma(severidade * cobertura) / soma(5 * cobertura)
    // ------------------------------------------------------------------
    static void calcularAfinidade(Resultado r, Map<String, Integer> severidade, int colaboradores) {
        double obtido = 0;
        double maximo = 0;
        for (Map.Entry<String, Double> c : r.modulo.cobertura.entrySet()) {
            int sev = severidade.getOrDefault(c.getKey(), 0);
            obtido += sev * c.getValue();
            maximo += SEVERIDADE_MAXIMA * c.getValue();
        }
        double afinidade = maximo == 0 ? 0 : 100.0 * obtido / maximo;
        if (colaboradores < r.modulo.minColaboradores) {
            afinidade *= FATOR_ESCALA;
            r.penalizadoPorEscala = true;
        }
        r.afinidade = afinidade;
    }

    // Passo 4: classificação por faixas de afinidade
    static void classificar(Resultado r) {
        if (r.afinidade >= LIMITE_RECOMENDADO) {
            r.classe = "RECOMENDADO";
        } else if (r.afinidade >= LIMITE_OPCIONAL) {
            r.classe = "OPCIONAL";
        } else {
            r.classe = "NAO PRIORITARIO";
        }
        // O núcleo (Employee Central) é pré-requisito de tudo: sempre entra.
        if (r.modulo.fundacao && !r.classe.equals("RECOMENDADO")) {
            r.classe = "RECOMENDADO";
        }
    }

    // Passo 5: puxa pré-requisitos dos módulos recomendados (recursivo)
    static void resolverDependencias(Map<String, Resultado> res) {
        boolean mudou = true;
        while (mudou) {
            mudou = false;
            for (Resultado r : new ArrayList<>(res.values())) {
                if (!emEscopo(r)) {
                    continue;
                }
                for (String dep : r.modulo.dependencias) {
                    Resultado d = res.get(dep);
                    if (!emEscopo(d)) {
                        d.classe = "POR DEPENDENCIA";
                        mudou = true;
                    }
                }
            }
        }
    }

    static boolean emEscopo(Resultado r) {
        return r.classe.equals("RECOMENDADO") || r.classe.equals("POR DEPENDENCIA");
    }

    // Passo 6: onda de implantação (memoização + recursão sobre dependências)
    static int calcularOnda(Resultado r, Map<String, Resultado> res, Map<String, Integer> memo) {
        if (memo.containsKey(r.modulo.nome)) {
            return memo.get(r.modulo.nome);
        }
        int onda;
        if (r.modulo.fundacao) {
            onda = 1;
        } else if (r.classe.equals("POR DEPENDENCIA")) {
            onda = 1; // pré-requisitos vêm cedo
        } else if (r.afinidade >= LIMITE_ONDA_1 && r.modulo.complexidade <= COMPLEXIDADE_MAX_ONDA_1) {
            onda = 1; // quick win
        } else {
            onda = 2;
        }
        if (r.modulo.exigeDadosLimpos) {
            onda = Math.max(onda, 2); // IA/analytics só depois que o cadastro estiver limpo
        }
        for (String dep : r.modulo.dependencias) {
            onda = Math.max(onda, calcularOnda(res.get(dep), res, memo));
        }
        memo.put(r.modulo.nome, onda);
        return onda;
    }

    // Justificativa automática: as dores mais graves que o módulo resolve
    static String justificar(Resultado r, Map<String, Integer> severidade, Map<String, Necessidade> dores) {
        List<String[]> itens = new ArrayList<>();
        for (Map.Entry<String, Double> c : r.modulo.cobertura.entrySet()) {
            int sev = severidade.getOrDefault(c.getKey(), 0);
            double peso = sev * c.getValue();
            if (peso > 0) {
                itens.add(new String[]{String.format(Locale.US, "%08.3f", peso), dores.get(c.getKey()).descricao
                        + " (sev " + sev + ")"});
            }
        }
        itens.sort((a, b) -> b[0].compareTo(a[0]));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, itens.size()); i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(itens.get(i)[1]);
        }
        if (r.penalizadoPorEscala) {
            sb.append(" [reduzido: empresa abaixo de ").append(r.modulo.minColaboradores).append(" colaboradores]");
        }
        if (r.classe.equals("POR DEPENDENCIA")) {
            sb.append(" [incluído por ser pré-requisito de outro módulo]");
        }
        return sb.length() == 0 ? "Nenhuma dor relevante do cenário é resolvida por este módulo" : sb.toString();
    }

    // ------------------------------------------------------------------
    // Execução completa do algoritmo para um cenário
    // ------------------------------------------------------------------
    static List<Resultado> executar(Map<String, Integer> severidade, int colaboradores) {
        Map<String, Necessidade> dores = new LinkedHashMap<>();
        for (Necessidade n : catalogoNecessidades()) {
            dores.put(n.id, n);
        }
        Map<String, Resultado> res = new LinkedHashMap<>();
        for (Modulo m : catalogoModulos()) {
            Resultado r = new Resultado(m);
            calcularAfinidade(r, severidade, colaboradores);
            classificar(r);
            res.put(m.nome, r);
        }
        resolverDependencias(res);
        Map<String, Integer> memo = new HashMap<>();
        for (Resultado r : res.values()) {
            r.onda = emEscopo(r) ? calcularOnda(r, res, memo) : 0;
            r.justificativa = justificar(r, severidade, dores);
        }
        List<Resultado> lista = new ArrayList<>(res.values());
        lista.sort((a, b) -> Double.compare(b.afinidade, a.afinidade));
        validar(lista);
        return lista;
    }

    // Passo 7: invariantes que NUNCA podem ser violados
    static void validar(List<Resultado> lista) {
        Map<String, Resultado> porNome = new HashMap<>();
        for (Resultado r : lista) {
            porNome.put(r.modulo.nome, r);
        }
        boolean temCore = false;
        for (Resultado r : lista) {
            if (r.modulo.fundacao && emEscopo(r)) {
                temCore = true;
            }
            if (emEscopo(r)) {
                for (String dep : r.modulo.dependencias) {
                    Resultado d = porNome.get(dep);
                    if (!emEscopo(d)) {
                        throw new IllegalStateException(r.modulo.nome + " sem pré-requisito: " + dep);
                    }
                    if (d.onda > r.onda) {
                        throw new IllegalStateException(r.modulo.nome + " (onda " + r.onda + ") antes de " + dep
                                + " (onda " + d.onda + ")");
                    }
                }
            }
        }
        if (!temCore) {
            throw new IllegalStateException("Employee Central deve estar sempre no escopo");
        }
    }

    // ------------------------------------------------------------------
    // Cenários
    // ------------------------------------------------------------------
    static Map<String, Integer> cenarioBase() {
        // Case HR Path: 2.500 colaboradores, várias localidades, processos descentralizados e manuais,
        // dificuldade de manter dados atualizados. Severidades derivadas do texto do enunciado;
        // as que NÃO aparecem no enunciado receberam valor baixo (premissa registrada no relatório).
        Map<String, Integer> s = new LinkedHashMap<>();
        s.put("N01", 5); // "dificuldade para manter os dados atualizados"
        s.put("N02", 5); // "muitas atividades manuais"
        s.put("N03", 4); // "operações em diferentes localidades"
        s.put("N04", 3); // premissa
        s.put("N05", 3); // premissa
        s.put("N06", 4); // premissa: ausências controladas manualmente
        s.put("N07", 3); // premissa
        s.put("N08", 4); // consequência de dados descentralizados
        s.put("N09", 3); // premissa
        s.put("N10", 2); // premissa
        s.put("N11", 3); // premissa
        s.put("N12", 2); // premissa: folha já atendida por prestador local
        s.put("N13", 4); // 2.500 usuários, processos manuais geram dúvidas
        s.put("N14", 1); // premissa
        return s;
    }

    static Map<String, Integer> comAjustes(Map<String, Integer> base, Object... pares) {
        Map<String, Integer> s = new LinkedHashMap<>(base);
        for (int i = 0; i < pares.length; i += 2) {
            s.put((String) pares[i], (Integer) pares[i + 1]);
        }
        return s;
    }

    // ------------------------------------------------------------------
    // Saída
    // ------------------------------------------------------------------
    static void imprimir(String titulo, int colaboradores, List<Resultado> lista) {
        System.out.println();
        System.out.println("=".repeat(110));
        System.out.println(titulo + "  |  colaboradores: " + colaboradores);
        System.out.println("=".repeat(110));
        System.out.printf("%-42s %9s %-16s %5s %6s%n", "MÓDULO", "AFINIDADE", "CLASSE", "ONDA", "COMPL.");
        System.out.println("-".repeat(110));
        for (Resultado r : lista) {
            System.out.printf(Locale.US, "%-42s %9.1f %-16s %5s %6d%n", r.modulo.nome, r.afinidade, r.classe,
                    r.onda == 0 ? "-" : String.valueOf(r.onda), r.modulo.complexidade);
        }
        System.out.println("-".repeat(110));
        for (int onda = 1; onda <= 2; onda++) {
            StringBuilder sb = new StringBuilder();
            int complexidade = 0;
            for (Resultado r : lista) {
                if (r.onda == onda) {
                    sb.append(sb.length() == 0 ? "" : ", ").append(r.modulo.nome);
                    complexidade += r.modulo.complexidade;
                }
            }
            System.out.println("ONDA " + onda + " (complexidade somada " + complexidade + "): "
                    + (sb.length() == 0 ? "-" : sb));
        }
        StringBuilder op = new StringBuilder();
        for (Resultado r : lista) {
            if (r.classe.equals("OPCIONAL")) {
                op.append(op.length() == 0 ? "" : ", ").append(r.modulo.nome);
            }
        }
        System.out.println("OPCIONAIS (avaliar em fase futura): " + (op.length() == 0 ? "-" : op));
        System.out.println();
        System.out.println("Justificativas (módulos no escopo):");
        for (Resultado r : lista) {
            if (emEscopo(r)) {
                System.out.println(" - " + r.modulo.nome + ": " + r.justificativa);
            }
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> base = cenarioBase();

        imprimir("CENÁRIO A - CASE HR PATH (cenário oficial do desafio)", 2500, executar(base, 2500));

        imprimir("CENÁRIO B - mesma empresa, mas COM folha de pagamento sem integração (N12 = 5)", 2500,
                executar(comAjustes(base, "N12", 5), 2500));

        imprimir("CENÁRIO C - empresa pequena (300 colaboradores), mesmas dores do case", 300,
                executar(base, 300));

        imprimir("CENÁRIO D - foco em talentos (desempenho, capacitação e sucessão = 5; remuneração = 4)", 2500,
                executar(comAjustes(base, "N07", 5, "N09", 5, "N10", 5, "N11", 4), 2500));

        System.out.println();
        System.out.println("VALIDAÇÃO: todos os cenários passaram nas verificações de dependência e de ordem das ondas.");
    }
}
