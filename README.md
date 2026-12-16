# Manutenção em Dia

App Android, escrito em Kotlin, para controlar a manutenção de bens (carro, casa, caixa d'água, ar-condicionado...) e encontrar prestadores de serviço por perto.

Trabalho da disciplina de **Padrões de Projeto**. O app foi construído primeiro de forma direta; depois, padrões GoF foram aplicados onde resolviam um problema real do código.

## Padrões de projeto

| Padrão | Onde | Problema que resolve |
|---|---|---|
| **Strategy** | `logica/OrdenacaoStrategy.kt` (`OrdenacaoStrategy`, `OrdenacaoPorDistanciaStrategy`, `OrdenacaoPorNotaStrategy`), usado por `buscarPrestadores` | A busca (RF08) escolhia a ordenação com um `enum` e um `when`, e cada critério novo obrigava a mexer na função de busca. Agora a tela escolhe o algoritmo, e um critério novo é só mais uma implementação. |
| **Factory** | `logica/lembretes/CanalLembreteFactory.kt`, usado por `PainelActivity` | O painel (RF05) instanciava as classes concretas dos canais e montava o caminho de `lembretes.txt`, que o botão "Ver arquivo" também usava. Agora a tela só conhece a interface `CanalLembrete`, e os canais e o arquivo são definidos num só lugar. |
| **Facade** | `logica/RegistroManutencaoFacade.kt`, usado por `RegistrarManutencaoActivity` | Registrar uma manutenção (RF03) mexe em três repositórios e aplica duas regras: recalcular o vencimento e atualizar o km do carro. Tudo isso ficava dentro da Activity, sem como testar. Agora a tela faz uma única chamada, e a regra tem testes JUnit. |

## Tecnologias

| Item | Escolha |
|---|---|
| Linguagem | Kotlin 2.2.10 |
| Build | Gradle 9.5.0 (wrapper), Android Gradle Plugin 9.3.1, versões em `gradle/libs.versions.toml` |
| SDK | compileSdk/targetSdk 37, minSdk 26 |
| Interface | Layouts XML com ViewBinding, Material Components 3 e RecyclerView |
| Persistência | Arquivos JSON no armazenamento interno do app (`filesDir`), com kotlinx.serialization |
| Datas | `java.time` (`LocalDate`) |
| Testes | JUnit 4 (lógica pura, sem emulador) |

## Como executar

Requisitos: JDK 17 ou superior e o Android SDK. O Android Studio já traz os dois.

- **Android Studio:** abra a pasta do projeto e rode a configuração `app`.
- **Linha de comando** (com um emulador aberto ou um aparelho conectado):

```bash
./gradlew installDebug
```

```bash
./gradlew testDebugUnitTest
```

## Estrutura de pastas

```
app/src/main/java/dev/nario/manutencao/
├── model/        classes de dados (Bem, Carro, BemGeral, TarefaManutencao, ManutencaoRealizada,
│                 StatusTarefa, Prestador, CategoriaPrestador, DadosFavoritos)
├── data/         ArmazenamentoJson + um repositório por arquivo JSON
├── logica/       regras sem dependência de tela: painel, lembretes, Haversine, busca, contato,
│                 OrdenacaoStrategy e RegistroManutencaoFacade
│   └── lembretes/  Lembrete, CanalLembrete, CanalConsole, CanalArquivoTexto, CanalLembreteFactory
└── ui/           Activities e adapters
    ├── MainActivity      menu inicial
    ├── bens/             lista, cadastro e detalhe do bem
    ├── tarefas/          cadastro de tarefa, detalhe e registro de manutenção
    ├── painel/           painel de pendências e lembretes
    └── prestadores/      cadastro, busca/próximos (mapa simulado) e favoritos
app/src/main/res/
├── layout/       activity_*.xml, item_*.xml
└── values/       colors, dimens, styles, themes, strings (+ arquivos *_prestadores.xml)
app/src/test/     testes JUnit
```

## Onde cada requisito está

| RF | O que faz | Principais arquivos |
|---|---|---|
| RF01 | Cadastro de bens: carro (placa e km atual) ou outro bem (nome e local) | `model/Bem.kt`, `data/BemRepositorio.kt`, `ui/bens/*` |
| RF02 | Tarefas com periodicidade por tempo, por km ou por ambos | `model/TarefaManutencao.kt`, `data/TarefaRepositorio.kt`, `ui/tarefas/CadastroTarefaActivity.kt` |
| RF03 | Registro de manutenção realizada e recálculo do vencimento | `model/ManutencaoRealizada.kt`, `logica/RegistroManutencaoFacade.kt`, `ui/tarefas/RegistrarManutencaoActivity.kt`, `TarefaManutencao.comNovaRealizacao` |
| RF04 | Painel ordenado por urgência (VENCIDA, PRÓXIMA, EM DIA) | `logica/PainelPendencias.kt`, `ui/painel/PainelActivity.kt` |
| RF05 | Lembretes por 2 canais: console (Logcat) e arquivo de texto | `logica/lembretes/*` (canais criados em `CanalLembreteFactory`), `ui/painel/PainelActivity.kt` |
| RF06 | Cadastro de prestadores | `model/Prestador.kt`, `data/PrestadorRepositorio.kt`, `ui/prestadores/CadastroPrestadorActivity.kt` |
| RF07 | Prestadores próximos a um ponto (Haversine), contato por telefone ou WhatsApp e mapa simulado | `logica/Geo.kt`, `logica/Contato.kt`, `ui/prestadores/BuscaPrestadoresActivity.kt`, `MapaSimuladoView.kt` |
| RF08 | Busca com filtros combinados e ordenação por distância ou nota | `logica/BuscaPrestadores.kt`, `logica/OrdenacaoStrategy.kt` |
| RF09 | Favoritar, desfavoritar, listar favoritos e desfazer a última ação | `model/Favoritos.kt`, `data/FavoritosRepositorio.kt`, `ui/prestadores/FavoritosActivity.kt` |

Cada RF foi registrado em um commit próprio (`git log --oneline`).

## Regras adotadas

- **Base do vencimento:** a data e o km da última realização. No cadastro da tarefa, o padrão é hoje e o km atual do carro. A cada manutenção registrada, a base passa a ser a realização mais recente.
- **Periodicidade por km:** só vale para carros. Quando a tarefa tem as duas regras, vale a que vencer primeiro: o status é o mais urgente entre tempo e km.
- **Status:**
  - **VENCIDA:** passou da data ou do km limite. Uma tarefa que vence hoje ainda conta como PRÓXIMA.
  - **PRÓXIMA:** faltam até 30 dias ou até 500 km.
  - **EM DIA:** o restante.
- **Km do carro:** se a manutenção registrada informa um km maior que o atual, o km do carro é atualizado.
- **Lembretes:** só as tarefas VENCIDAS e PRÓXIMAS geram lembrete. Para criar um canal novo, basta implementar `CanalLembrete` e incluí-lo em `CanalLembreteFactory`. O código das tarefas e do painel não muda.
- **WhatsApp:** o link é `https://wa.me/<número>`, com o código do país 55 incluído quando ele não estiver no número.

## Arquivos de dados

Ficam em `/data/data/dev.nario.manutencao/files/`:

| Arquivo | Conteúdo |
|---|---|
| `bens.json` | bens |
| `tarefas.json` | tarefas de manutenção |
| `manutencoes.json` | manutenções realizadas |
| `prestadores.json` | prestadores de serviço |
| `favoritos.json` | ids favoritos e histórico das ações (usado pelo desfazer) |
| `lembretes.txt` | lembretes gravados pelo canal de arquivo |

Para inspecionar no emulador:

```bash
adb shell run-as dev.nario.manutencao cat files/bens.json
```

## Estilização

O visual é propositalmente simples. Cores, tamanhos e estilos ficam centralizados em `app/src/main/res/values/`, e os layouts não usam valores literais. Para aplicar outro design, altere esses arquivos:

- `colors.xml` e `colors_prestadores.xml`
- `dimens.xml` e `dimens_prestadores.xml`
- `styles.xml` e `styles_prestadores.xml`
- `themes.xml`
