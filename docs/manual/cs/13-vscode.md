# Práce ve VS Code

Tady přichází odměna. Vše z předchozích kapitol — balíčky, reference, mapování, role — je prostý text, a prostý text sám o sobě není o nic lepší než YAML, který nahrazuje. Co dělá strukturu TTR smysluplnou, je to, že jí editor *rozumí*. Tato stránka projde, co rozšíření pro VS Code nabízí, a každou funkci zarámuje otázkou: *dokázal by to starý YAML?* Odpověď je skoro vždy ne.

## Začínáme

Nainstalujte rozšíření TTR a otevřete složku, která obsahuje `modeler.toml`. Rozšíření rozpozná soubory `.ttr` a `.ttrg`, spustí jazykový server a zaindexuje celý projekt. Od té chvíle je editace interaktivní: funkce níže jsou živé při psaní, napříč všemi soubory projektu naráz.

(Pro spuštění rozšíření ze zdrojů během vývoje otevřete `packages/vscode-ext` ve VS Code a stiskněte F5 — spustí se Extension Development Host s načteným rozšířením.)

## Průběžná kontrola (linting)

Při psaní kontrola ověřuje celý model a podtrhává problémy — bez kroku sestavení, bez ukládání. Diagnostiky jsou ty, na které se odkazuje celá tato příručka:

- **Nerozluštěné reference.** Nasměrujte cizí klíč na `db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZ` (překlep) a cesta se okamžitě podtrhne. YAML řetězec `join: "… = QSKUPZBOZI_DF.IDSKUPZBOZ"` tam tiše seděl, dokud se za běhu něco nerozbilo.
- **Rozbitá mapování.** Přejmenujte sloupec a každé `er2db_attribute`, které na něj mířilo, se rozsvítí.
- **Problémy s importy.** Nepoužité importy, duplicity, reference na balíčky, které jste zapomněli importovat, nejednoznačné názvy — každý je označen kódem ze stránky [Balíčky a importy](10-balicky-a-importy.md).
- **Strukturální chyby.** Blok `graph` v souboru `.ttr`, definice v `.ttrg`, deklarovaný `package`, který neodpovídá složce.

Každá diagnostika nese kód (jako `unresolved-reference` nebo `unimported-reference`) a zprávu, zobrazené v textu i shromážděné v panelu Problémy. Úplný katalog je v [Referenční příručce](14-reference.md).

> Tato jediná funkce je hlavním důvodem odejít od YAML. Model je pavučina křížových referencí a TTR průběžně kontroluje každé vlákno. Starší formát nekontroloval žádné.

## Zvýrazňování syntaxe

Soubory `.ttr` se barví dvěma způsoby. Gramatika TextMate dává okamžité barvení tokenů — klíčová slova (`def`, `schema`, `package`), druhy (`table`, `entity`), řetězce, čísla. Navrch jazykový server přidává **sémantické** zvýraznění, které barví tokeny podle toho, na co se skutečně rozluští, takže reference na entitu vypadá jinak než reference na atribut, i když jsou obě tečkovými cestami. Výsledek rozlišuje význam, ne jen lexikální tvar.

## Přehled symbolů a drobečky

Každá definice je symbol. Pohled Outline ukazuje procházitelný strom souboru — tabulky s jejich sloupci, entity s jejich atributy — a lišta drobečků (breadcrumbs) nahoře v editoru umožní v něm skákat. Napříč projektem **Open Symbol by Name** (`Ctrl/Cmd-T`) najde kteroukoli entitu, tabulku, atribut nebo relaci podle názvu, ať žije kdekoli. YAML soubor vám dal textové hledání; TTR dává skutečný index symbolů.

## Přejít na definici a najít reference

Postavte kurzor na kteroukoli referenci a **Přejít na definici** skočí na věc, kterou pojmenovává — z `er.entity.artikl.id_produktu` ve `join` na deklaraci atributu, z `target` u `er2db_attribute` na sloupec, napříč soubory i balíčky. **Najít všechny reference** dělá opak: vyberte sloupec a uvidíte každý cizí klíč, mapování a index, který ho používá.

To je rozdíl, který se násobí. Porozumět YAML modelu znamenalo grepovat řetězce a doufat, že názvy jsou napsané konzistentně. V TTR jsou propojení skutečné hrany, které editor projde za vás.

## Najetí myší (hover)

Najeďte na kteroukoli referenci a uvidíte druh cíle a jeho `description`. Proto se psaní dobrých vlastností `description` vyplácí — stávají se dokumentací v textu všude, kde se objekt používá, ne jen tam, kde je definovaný.

## Automatické doplňování

Když začnete psát referenci, editor nabídne doplnění z projektových symbolů: entity, na které lze nasměrovat relaci, sloupce dostupné pro cizí klíč, druhy platné po `def`. Strávíte méně času vzpomínáním na přesné názvy a méně času překlepy — a návrhy respektují rozsah a importy.

## Bezpečné přejmenování

Přejmenujte symbol (`F2`) a editor aktualizuje definici **i každou referenci na ni**, napříč všemi soubory. Přejmenujte entitu a její mapování, relace a položky v grafech ji budou následovat. Přejmenujte balíček — s kurzorem na řádku `package` — a přesun se rozšíří po celém projektu. Protože nástroje vědí, co na co ukazuje, je přejmenování přesné, ne riskantní hledej-a-nahraď. Konfliktní přejmenování (název už existuje) jsou odmítnuta s vysvětlující chybou místo aby tiše vyrobila rozbitý model.

## Formátování a rychlé opravy

Rozšíření na vyžádání formátuje soubory `.ttr` a normalizuje odsazení a mezery, takže diffy zůstávají o významu, ne o bílých znacích. Tam, kde má diagnostika zřejmý lék, nabídne **rychlá oprava** (žárovka) jeho provedení — například odstranění nepoužitého importu. Existují i refaktorovací akce, jako vytažení inline definice do samostatné.

## Grafický návrhář

Vedle textového editoru návrhář vykresluje [grafy](11-grafy.md) vizuálně: otevřete `.ttrg` a uvidíte entity a relace rozvržené jako diagram. Stojí za ním tentýž jazykový server, takže obrázek a text si nikdy neodporují — jsou to dva pohledy na jeden model. Uspořádejte uzly v návrháři a pozice se zapíšou zpět do souboru `.ttrg` jako prostý text, který lze recenzovat.

## Proč je tohle argument pro TTR

Vezměte ty funkce dohromady — průběžná kontrola, skutečná navigace, bezpečná přejmenování, dokumentace při najetí, doplňování. Každá existuje proto, že struktura TTR umožní nástroji *vědět, co váš text znamená*. Starší YAML nesl stejná fakta, ale žádný význam, takže ho editor mohl vždy brát jen jako text. Přechod na TTR je v praxi přechodem od „dokumentu o vašem modelu“ k „modelu, kterému vaše nástroje rozumějí“.

Vyčerpávající detaily o každém druhu, typu a diagnostice najdete v [Referenční příručce](14-reference.md).
