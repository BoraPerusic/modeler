# Úvod

## Co je TTR

TTR je **modelovací jazyk**. Slouží k tomu, abyste v prostém textu zapsali, jak vaše data vypadají: tabulky v databázi, obchodní entity, které reprezentují, a jak se tyto dva pohledy navzájem překrývají. Soubory, které píšete, kontrolují, prochází a vizualizují nástroje v editoru (rozšíření pro VS Code a grafický návrhář), ale samotné TTR je jen text. Verzuje se jako kód, recenzuje se jako kód a porovnává se (diff) jako kód.

TTR data popisuje, nespouští je. Neexistuje žádný dotazovací engine TTR ani migrační nástroj zabudovaný do tohoto jazyka. Model TTR je *popis*, který čtou jiné systémy. Představte si ho jako schéma databáze v diagramu — jen dostatečně přesné na to, aby ho dokázal ověřit stroj.

## Co nahrazuje

Mnoho týmů už své modely popisuje v **YAML** — jeden soubor na obchodní oblast, každý s výčtem entit, jejich sloupců, databázové tabulky za nimi a vazeb mezi nimi. Funguje to, jenže YAML o vašem modelu nic neví. Nepozná, že vazba ukazuje na sloupec, který už neexistuje, že si dvě entity nárokují stejnou tabulku nebo že jste překlepli název atributu. Zjistíte to za běhu, nebo nikdy.

TTR uchovává stejné informace, ale dává jim strukturu, které nástroje rozumějí. Překlepnutá reference se podtrhne, jakmile ji napíšete. „Přejít na definici“ skočí z atributu na sloupec, na který se mapuje. Přejmenování je bezpečné, protože nástroje vědí, co na co odkazuje. Pokud přicházíte od YAML modelů, přečtěte si [YAML vs TTR](03-yaml-vs-ttr) — ukazuje stejný model oběma způsoby.

## Pro koho je tato příručka

Znáte SQL. Přečtete `CREATE TABLE`, rozumíte primárním a cizím klíčům, spojením (joins) a nullovatelnosti. **Nestrávili** jste roky formálním datovým modelováním a pojmy jako „konceptuální vs. logický model“, „dimenze“ nebo „bridge entita“ jsou pro vás mlhavé nebo nové. To je přesně ten správný výchozí bod. Tato příručka staví na tom, co už o SQL víte, a modelovací myšlenky zavádí jednu po druhé, vždy s konkrétním příkladem.

## Jak TTR vidí model

Naprosto klíčová myšlenka v TTR je, že jeden model se popisuje z **několika koordinovaných úhlů**, kterým se říká *schémata*. (Pro člověka od SQL je to matoucí: „schéma“ zde neznamená databázový jmenný prostor, nýbrž *perspektivu* na model.) Schémata jsou čtyři:

- **`db`** — fyzická databáze: tabulky, sloupce, klíče, indexy, cizí klíče. Tato část vypadá nejvíc jako SQL.
- **`er`** — konceptuální pohled entit a vztahů: obchodní entity a jak spolu souvisejí, nezávisle na tom, jak jsou zrovna uloženy.
- **`map`** — most: která entita je uložena ve které tabulce, který atribut je který sloupec.
- **`cnc`** — sémantické role (faktová, dimenze a podobně), které klasifikují entity pro účely datového skladu.

Nemusíte používat všechna čtyři. Model může být jen `db`, jen `er`, nebo jejich libovolná kombinace. Síla TTR ale spočívá v popisu více než jedné roviny a v jejich propojení. Následující stránka, [TTR pro uživatele SQL](02-ttr-pro-sql), to rozebírá na konkrétním porovnání.

## Jak číst tuto příručku

Chcete-li si rychle vyzkoušet práci v praxi, prolétněte tuto stránku a [TTR pro uživatele SQL](02-ttr-pro-sql) a pak rovnou na [Váš první model](04-prvni-model). Pokud raději nejdřív pochopíte tvar jazyka, čtěte sekce *Začínáme* a *Jazyk* popořadě. [Referenční příručka](14-reference) na konci slouží k vyhledávání, ne ke čtení od začátku do konce.

Každý příklad v této příručce pochází z jednoho malého, ale úplného modelu — fakturačního modelu **artiklů a produktů** s odběrateli, obchodními kanály a tržními skupinami. Celý ho najdete ve složce [`examples/`](https://github.com/BoraPerusic/modeler/tree/main/docs/manual/cs/examples) a můžete si ho při čtení otevřít v editoru.
