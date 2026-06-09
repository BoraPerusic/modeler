# Základy syntaxe

Tato stránka vysvětluje interpunkci a strukturu společnou všem souborům TTR, aby se pozdější kapitoly mohly soustředit na význam. Nic z toho není překvapivé; je to blíž JSON než SQL.

## Tvar souboru

Soubor `.ttr` má až čtyři druhy řádků, v tomto pořadí:

```ttr
package billing.invoicing             // 1. volitelně: do kterého balíčku soubor patří
import billing.products.er.entity.produkt // 2. volitelně: reference napříč balíčky
schema er namespace entity            // 3. volitelně: schéma (perspektiva) pro to, co následuje
def entity artikl { … }               // 4. nula nebo více definic
```

`package` a `import` jsou důležité teprve tehdy, když model přesáhne jednu složku — viz [Balíčky a importy](10-balicky-a-importy.md). U modelu v jedné složce často píšete jen řádek `schema` a své definice.

## Definice

Každý objekt uvozuje `def`, následovaný jeho **druhem**, jeho **názvem** a tělem vlastností ve složených závorkách:

```ttr
def <druh> <název> { <vlastnosti> }
```

```ttr
def column NAZEV_ZBOZI { type: text, optional: true }
```

Druhy jsou pevně dané jazykem — `table`, `column`, `entity`, `attribute`, `relation`, `fk` a tak dále. Úplný seznam je v [Referenční příručce](14-reference.md). Název je identifikátor, který si volíte sami.

## Vlastnosti

Tělo je čárkou oddělený seznam dvojic `klíč: hodnota`. Oddělovačem může být dvojtečka nebo rovnítko — obojí je platné, vyberte si jedno a držte se ho:

```ttr
def column id { type: int, isKey: true }     // styl s dvojtečkou
def column id { type = int, isKey = true }    // styl s rovnítkem — totožný význam
```

Koncové čárky jsou povolené všude, což udržuje diffy čisté:

```ttr
columns: [
    def column IDZBOZI   { type: int },
    def column NAZEV_ZBOZI { type: text },   // koncová čárka nevadí
]
```

Mezery a zalomení řádků nejsou významné. Kompaktní jednořádkové i odsazené víceřádkové zápisy v této příručce se parsují identicky.

## Hodnoty

Hodnoty vlastností nabývají několika tvarů:

| Tvar | Příklad |
|---|---|
| Řetězec | `"Aktivní zákazníci"` |
| Víceřádkový řetězec | `"""První řádek.<br>Druhý řádek."""` (trojité uvozovky) |
| Číslo | `42`, `3.14`, `1e-5` |
| Pravdivostní | `true`, `false` |
| Null | `null` |
| Identifikátor | `int`, `název_artiklu`, `er.entity.artikl` |
| Seznam | `["a", "b"]` nebo `[db.dbo.QZBOZI_DF.KOD_ZBOZI]` |
| Objekt | `{ from: "1", to: "0..*" }` |

Identifikátory mohou být **tečkové cesty** — `er.entity.artikl.id_artiklu` — což je způsob, jak TTR odkazuje na jiné definice. Tečková cesta se čte segment po segmentu: schéma, jmenný prostor, objekt, podobjekt. Reference se kontrolují: když ukážete na něco, co neexistuje, editor to podtrhne.

Řetězce lze **lokalizovat** pomocí objektu, jehož klíče jsou jazykové značky:

```ttr
displayLabel: { cs: "Artikl", en: "Item" }
```

Takto TTR nese české i anglické popisky v jednom modelu — jediný zdroj pravdy místo paralelních souborů.

## Typy

Hodnota `type` je buď jednoduchý název typu, nebo objekt přidávající délku/přesnost:

```ttr
type: int
type: text
type: { type: varchar, length: 40 }
type: { type: decimal, length: 19, precision: 2 }
```

Vestavěné názvy typů zahrnují `int`, `integer`, `float`, `double`, `decimal`, `number`, `bool`, `boolean`, `text`, `string`, `char`, `varchar`, `date`, `datetime`, `timestamp`, plus `object` a `list`. Úplný seznam a vztah k SQL typům je v [Referenční příručce](14-reference.md).

## Inline vs. samostatné definice

Sloupce, atributy, indexy, omezení a parametry lze psát **inline** uvnitř jejich rodiče (obvyklý styl):

```ttr
def table QZBOZI_DF {
    columns: [
        def column IDZBOZI     { type: int, isKey: true },
        def column NAZEV_ZBOZI { type: text, optional: true }
    ]
}
```

Jediná inline definice závorky nepotřebuje:

```ttr
columns: def column IDZBOZI { type: int, isKey: true }
```

Oba tvary znamenají totéž. Inline je konvenční a čte se nejlépe.

## Komentáře

`//` uvozuje řádkový komentář; `/* … */` se táhne přes více řádků. Používejte je k vyjádření záměru — i když dobrá vlastnost `description` je obvykle lepší, protože nástroje popisy zobrazují při najetí myší.

```ttr
def column KOD_ZBOZI { type: text, description: "Unikátní kód artiklu" } // jedinečný v rámci produktu
```

S interpunkcí za námi pokrývají následující stránky to, co každé schéma vlastně umožňuje říct — počínaje tím nejvíce SQL-podobným, [schématem DB](06-db-schema.md).
