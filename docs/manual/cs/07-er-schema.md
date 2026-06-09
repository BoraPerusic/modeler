# Schéma ER

Schéma `er` popisuje data tak, jak o nich mluví byznys — **entity** s **atributy**, propojené **relacemi** — nezávisle na tom, jak jsou fyzicky uložena. Je to první část TTR bez přímé obdoby v SQL a první místo, kde se modelování vyplatí.

Soubor s konceptuálními definicemi začíná řádkem:

```ttr
schema er namespace entity
```

`entity` je konvenční jmenný prostor pro schéma ER (nastavený v `modeler.toml`). Každá entita pak žije na `er.entity.<název>`.

## Proč vůbec modelovat pojmy

Tabulky už máte. Proč popisovat druhou, paralelní sadu „entit“?

Protože tabulky utváří rozhodnutí o ukládání, ne význam. Fyzická tabulka se jmenuje `QZBOZI_DF` (kvůli historii systému), kód schovává do `IDSKUPZBOZI` a používá `VLPLATI` ve významu „platnost“. *Pojem* je čistší: artikl, který má kód, název a patří pod produkt. Pohled ER umožní zapsat tu čistou verzi jednou, v obchodním jazyce, a — skrze [mapování](08-mapovani.md) — ji svázat s rozpačitou fyzickou realitou. Diagramy, dokumentace, vyhledávání i role datového skladu se věší na konceptuální pohled, ne na fyzický.

Pokud máte vždy přesně jednu tabulku na pojem se shodnými názvy, pohled ER přidá málo. Jakmile se názvy rozejdou, tabulky se rozdělí nebo sloučí, nebo chcete byznysu přívětivé diagramy, vyplatí se.

## Entity a atributy

```ttr
schema er namespace entity

def entity artikl {
    description: "Evidence všech artiklů a jejich vlastností.",
    displayLabel: { cs: "Artikl", en: "Item" },
    nameAttribute: název_artiklu,
    codeAttribute: kód_artiklu,
    roles: [dimension],
    attributes: [
        def attribute id_artiklu    { type: int, isKey: true },
        def attribute kód_artiklu   { type: text, optional: true },
        def attribute název_artiklu { type: text, optional: true },
        def attribute id_produktu   { type: int, optional: true },
        def attribute stav {
            type: int,
            optional: true,
            valueLabels: { "1": { cs: "Aktivní", en: "Active" }, "0": { cs: "Neaktivní", en: "Inactive" } }
        }
    ]
}
```

Vlastnosti na úrovni entity:

- **`description`** — co tento pojem je.
- **`displayLabel`** — lokalizovaný, lidsky čitelný název pro diagramy a rozhraní (`{ cs: "Artikl", en: "Item" }`). *Identifikátor* entity (`artikl`) je pro reference; `displayLabel` je pro lidi.
- **`nameAttribute`** — který atribut je lidsky čitelný název entity (zde `název_artiklu`). Nástroje jím popisují řádky.
- **`codeAttribute`** — který atribut je krátký obchodní kód nebo přirozený klíč (zde `kód_artiklu`).
- **`roles`** — sémantická klasifikace; viz [CNC role](09-cnc-role.md).
- **`aliases`** — alternativní názvy, které byznys používá, např. `["zboží", "položka"]`, užitečné pro vyhledávání.

`attribute` je vlastnost entity:

- **`type`** — stejný typový systém jako u sloupců.
- **`isKey`** — značí konceptuální klíč.
- **`optional`** — `true` pro nullovatelný; atributy jsou, stejně jako sloupce, ve výchozím stavu povinné.
- **`valueLabels`** — pojmenovává význam číselníkových hodnot. `stav` ukládá `1`/`0`; `valueLabels` zaznamenává, že `1` znamená „Aktivní“ a `0` „Neaktivní“, lokalizovaně. To je modelovací odpověď na SQL zvyk samostatné číselníkové tabulky nebo komentáře.

Všimněte si, že názvy atributů (`id_artiklu`, `název_artiklu`) jsou čisté obchodní názvy — ne fyzické názvy sloupců (`IDZBOZI`, `NAZEV_ZBOZI`). Propojení obojího je úkolem mapování, ne entity.

## Relace

`relation` je pojmenovaný vztah mezi dvěma entitami s explicitní kardinalitou. Je to konceptuální protějšek cizího klíče, ale bohatší:

```ttr
def relation artikl_produkt {
    description: "Artikl patří pod nadřazený produkt.",
    from: er.entity.artikl,
    to: billing.products.er.entity.produkt,
    cardinality: { from: "0..*", to: "0..1" },
    join: [{ from: er.entity.artikl.id_produktu, to: billing.products.er.entity.produkt.id_produktu }]
}
```

- **`from` / `to`** — dvě entity, cestou.
- **`cardinality`** — objekt s násobnostmi `from` a `to`. Čtěte jako „z pohledu strany `from` má strana `to` násobnost X“. Zde `{ from: "0..*", to: "0..1" }` znamená: každý produkt má nula nebo více artiklů a každý artikl patří nanejvýš pod jeden produkt — klasické N-k-1.
- **`join`** — které atributy entity zarovnávají. Je to seznam (možná i složená spojení), každá položka `{ from: <atribut>, to: <atribut> }`. Na rozdíl od řetězce `join` ve starším YAML je strukturovaný nad *atributy* a kontroluje se.

Řetězce kardinality používají malý slovník: `1`, `0..1`, `1..*`, `0..*`, `*`, `1..n`, `n`. Vyberte dvojici, která vyjadřuje obchodní pravidlo. Pár běžných tvarů:

| Vztah | `cardinality` |
|---|---|
| N-k-1 (každý artikl → jeden produkt) | `{ from: "0..*", to: "1" }` |
| 1-k-1 nepovinné | `{ from: "0..1", to: "1" }` |
| povinné 1-k-N | `{ from: "1..*", to: "1" }` |
| N-k-N | `{ from: "*", to: "*" }` (obvykle přes bridge entitu) |

## Relace napříč balíčky

V ukázkovém modelu se artikl (v `billing.invoicing`) vztahuje k produktu (v `billing.products`). Strana `to` jednoduše použije plnou cestu produktu:

```ttr
def relation artikl_produkt {
    from: er.entity.artikl,
    to: billing.products.er.entity.produkt,
    cardinality: { from: "0..*", to: "0..1" },
    join: [{ from: er.entity.artikl.id_produktu, to: billing.products.er.entity.produkt.id_produktu }]
}
```

Plné cesty se vždy rozluští; [Balíčky a importy](10-balicky-a-importy.md) ukazují, jak je zkrátit pomocí `import`.

## Konceptuální ukázkový model

Ukázkový model má entity `artikl`, `subjekt`, `obchodní_kanál`, `tržní_skupina`, `dobropis` v balíčku `billing.invoicing` a `produkt`, `podprodukt` v `billing.products`, propojené relacemi jako `artikl_produkt`, `podprodukt_produkt`, `obchodní_kanál_tržní_skupina` a `subjekt_obchodní_kanál`. Artikl stojí ve středu — odkazuje na produkt i podprodukt; právě takový tvar z něj činí přirozenou dimenzi, na čemž staví stránka [CNC role](09-cnc-role.md).

Zatím jsou pohledy ER a DB dva nepropojené popisy. [Mapování](08-mapovani.md) je svazuje dohromady.
