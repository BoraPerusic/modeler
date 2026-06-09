# Referenční příručka

Kapitola na vyhledávání, ne na učení. Shromažďuje druhy definic, typový systém, slovník vlastností, katalog diagnostik, tahák gramatiky a jeden kompletní příklad modelu.

## Schémata

| Schéma | Účel | Obvyklý jmenný prostor |
|---|---|---|
| `db` | Fyzická databáze — tabulky, sloupce, klíče, indexy, cizí klíče | `dbo` |
| `er` | Konceptuální — entity, atributy, relace | `entity` |
| `map` | Vzájemné přiřazení mezi `er` a `db` | `er2db` |
| `cnc` | Sémantické role (fact, dimension, …) | `role` |
| `query` | Dotazy a procedury | — |

Soubor volí schéma pomocí `schema <kód> [namespace <id>]`. Graf `.ttrg` pojmenuje své schéma pomocí `schema: <kód>`.

## Druhy definic

| Druh | Schéma | Klíčové vlastnosti |
|---|---|---|
| `model` | jakékoli | `version`, `description`, `tags` |
| `table` | `db` | `primaryKey`, `columns`, `indices`, `constraints`, `description` |
| `view` | `db` | `columns`, `definitionSql`, `description` |
| `column` | `db` | `type`, `optional`, `isKey`, `indexed`, `description` |
| `index` | `db` | `type` (`primary`/`secondary`/`ordered`/`btree`/`fulltext`), `columns` |
| `constraint` | `db` | `type` (`unique`/`not_null`), `columns` |
| `fk` | `db` | `from`, `to` (seznamy cest ke sloupcům), `description` |
| `procedure` | `query` | `parameters` (se `direction`), `resultColumns` |
| `entity` | `er` | `nameAttribute`, `codeAttribute`, `attributes`, `roles`, `displayLabel`, `aliases`, `labelPlural`, `mapping` |
| `attribute` | `er` | `type`, `isKey`, `optional`, `valueLabels`, `displayLabel`, `mapping` |
| `relation` | `er` | `from`, `to`, `cardinality`, `join`, `mapping` |
| `er2db_entity` | `map` | `entity`, `target` (`{ table }`), `whereFilter` |
| `er2db_attribute` | `map` | `attribute`, `target` (`{ column }`) |
| `er2db_relation` | `map` | `relation`, `fk` |
| `query` | `query` | `language`, `parameters`, `sourceText` |
| `role` | `cnc` | `label` (lokalizovaný), `description` |
| `er2cnc_role` | `map`/`cnc` | `entity`, `role` |
| `drill_map` | jakékoli | `from`, `to`, `args`, `display`, `override` |

Každý druh přijímá i `description` a `tags`. Mnoho druhů `er`/`db` přijímá také blok `search { … }`.

## Typový systém

`type` je jednoduchý název nebo strukturovaný objekt `{ type: <název>, length: <n>, precision: <n> }`.

| Typ TTR | Nejbližší SQL | Poznámka |
|---|---|---|
| `int`, `integer` | `INT` | |
| `float`, `double` | `FLOAT` / `DOUBLE` | |
| `decimal`, `number` | `DECIMAL(length, precision)` | pro měřítko použijte strukturovaný tvar |
| `bool`, `boolean` | `BIT` / `BOOLEAN` | |
| `text`, `string` | `TEXT` / `NVARCHAR(MAX)` | |
| `char`, `varchar` | `CHAR(n)` / `VARCHAR(n)` | `length` dává `n` |
| `date` | `DATE` | |
| `datetime`, `timestamp` | `DATETIME` / `TIMESTAMP` | |
| `object`, `list` | — | strukturované/složené hodnoty |

```ttr
type: int
type: { type: varchar, length: 40 }
type: { type: decimal, length: 19, precision: 2 }
```

## Běžné vlastnosti

| Vlastnost | Platí pro | Hodnota |
|---|---|---|
| `description` | vše | řetězec nebo `"""trojité uvozovky"""` |
| `tags` | vše | seznam řetězců |
| `type` | column, attribute, parameter | hodnota typu |
| `optional` | column, attribute | pravdivostní (výchozí `false`) |
| `isKey` | column, attribute | pravdivostní |
| `indexed` | column | pravdivostní |
| `primaryKey` | table | seznam názvů sloupců |
| `columns` | table, view | inline seznam `def column` |
| `indices` / `constraints` | table | inline seznam `def index` / `def constraint` |
| `from` / `to` | fk, relation | cesty ke sloupcům (fk) nebo k entitám (relation) |
| `cardinality` | relation | `{ from: "...", to: "..." }` |
| `join` | relation | `[{ from: <atribut>, to: <atribut> }]` |
| `nameAttribute` / `codeAttribute` | entity | název atributu |
| `roles` | entity | seznam názvů rolí |
| `displayLabel` | entity, attribute | lokalizovaný řetězec `{ cs: "...", en: "..." }` |
| `valueLabels` | attribute | `{ "1": { cs: "..." }, … }` |
| `aliases` | entity | seznam řetězců |
| `target` | er2db_entity/attribute | `{ table: … }` nebo `{ column: … }` |
| `whereFilter` | er2db_entity | objektový filtr, např. `{ VLPLATI: 1 }` |
| `language` | query | `SQL` / `TRANSFORMATION_DSL` / `DATAFRAME_DSL` / `REL_NODE` |
| `sourceText` | query | řetězec |
| `parameters` | query, procedure | `[{ name, type, label, direction? }]` |
| `direction` | parametr procedury | `IN` / `OUT` / `INOUT` |

Násobnosti kardinality: `1`, `0..1`, `1..*`, `0..*`, `*`, `1..n`, `n`.

## Katalog diagnostik

| Kód | Závažnost | Význam / oprava |
|---|---|---|
| `ttr/unresolved-reference` | Chyba | Reference neukazuje na nic. Zkontrolujte cestu a pravopis. |
| `ttr/unimported-reference` | Chyba | Holá reference na balíček, který jste neimportovali. Přidejte import nebo použijte plnou cestu. |
| `ttr/ambiguous-reference` | Chyba | Holý název, který poskytují dva hvězdičkové importy. Kvalifikujte ho. |
| `ttr/package-declaration-mismatch` | Chyba | Deklarovaný `package` ≠ cesta složky. Sjednoťte je. |
| `ttr/wrong-file-kind` | Chyba | `graph` v `.ttr`, nebo `def` v `.ttrg`. Přesuňte do správného typu souboru. |
| `ttr/unused-import` | Varování | Import, který se nikde nepoužívá. Smažte ho. |
| `ttr/duplicate-import` | Varování | Tentýž import dvakrát. Odstraňte duplicitu. |
| `ttr/wildcard-with-no-matches` | Varování | `import x.*`, kde `x` nemá definice. |
| `ttr/circular-package-dependency` | Varování | A importuje B a B importuje A. Rozbijte cyklus. |
| `ttr/graph-object-not-found` | Varování | `.ttrg` uvádí qname, který se už nerozluští. Aktualizujte graf. |
| `ttr/missing-package-declaration` | Info | Soubor je ve výchozím balíčku. Přidejte řádek `package`. |

(Plus kontroly podle druhu, např. duplicitní mapování inline i v `map` pro jeden atribut.)

## Tahák gramatiky

```
soubor      : package? import* (schema | graph)? definition*
package     : 'package' qualifiedName
import      : 'import' qualifiedName ('.' '*')?
schema      : 'schema' (db|er|map|cnc|query) ('namespace' id)?
definition  : 'def' druh id '{' property* '}'
graph       : 'graph' id '{' graphProperty* '}'

property    : klíč (':' | '=') hodnota
hodnota     : řetězec | číslo | bool | null | id | seznam | objekt
seznam      : '[' (hodnota (',' hodnota)*)? ','? ']'
objekt      : '{' (entry (','? entry)*)? ','? '}'
řetězec     : "..."  |  """ ... """
lokalizace  : '{' (jazyk (':'|'=') řetězec)* '}'   // { cs: "...", en: "..." }
cesta       : id ('.' id)*                          // er.entity.artikl.id_artiklu
```

Čárky mezi vlastnostmi jsou volitelné; koncové čárky jsou povolené; `//` a `/* */` jsou komentáře.

## Kompletní příklad modelu

Celý ukázkový model je ve složce [`examples/`](https://github.com/BoraPerusic/modeler/tree/main/docs/manual/cs/examples). Balíček `billing.invoicing` je samostatný a ukazuje všechna tři jádrová schémata pohromadě. Konceptuální entita:

```ttr
// billing/invoicing/artikl.ttr
package billing.invoicing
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
        def attribute id_produktu   { type: int, optional: true }
    ]
}
```

Fyzická tabulka a cizí klíč:

```ttr
// billing/invoicing/db.ttr (výřez)
package billing.invoicing
schema db namespace dbo

def table QZBOZI_DF {
    primaryKey: ["IDZBOZI"],
    columns: [
        def column IDZBOZI     { type: int, isKey: true },
        def column KOD_ZBOZI   { type: text, optional: true, indexed: true },
        def column NAZEV_ZBOZI { type: text, optional: true },
        def column IDSKUPZBOZI { type: int, optional: true, indexed: true }
    ],
    constraints: [ def constraint UQ_QZBOZI_KOD { type: unique, columns: ["KOD_ZBOZI"] } ]
}

def table QSKUPZBOZI_DF {
    primaryKey: ["IDSKUPZBOZI"],
    columns: [
        def column IDSKUPZBOZI   { type: int, isKey: true },
        def column NAZEV_SKUPZBOZI { type: text, optional: true }
    ]
}

def fk fk_artikl_produkt {
    from: [db.dbo.QZBOZI_DF.IDSKUPZBOZI],
    to:   [db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI]
}
```

A mapování, které je svazuje:

```ttr
// billing/invoicing/map.ttr (výřez)
package billing.invoicing
schema map

def er2db_entity artikl { entity: er.entity.artikl, target: { table: db.dbo.QZBOZI_DF } }

def er2db_attribute artikl.id_artiklu    { attribute: er.entity.artikl.id_artiklu,    target: { column: db.dbo.QZBOZI_DF.IDZBOZI } }
def er2db_attribute artikl.kód_artiklu   { attribute: er.entity.artikl.kód_artiklu,   target: { column: db.dbo.QZBOZI_DF.KOD_ZBOZI } }
def er2db_attribute artikl.název_artiklu { attribute: er.entity.artikl.název_artiklu, target: { column: db.dbo.QZBOZI_DF.NAZEV_ZBOZI } }
def er2db_attribute artikl.id_produktu   { attribute: er.entity.artikl.id_produktu,   target: { column: db.dbo.QZBOZI_DF.IDSKUPZBOZI } }
```

Balíček `billing.products` přidává entity `produkt` a `podprodukt`, na které artikl odkazuje napříč balíčky. Kompletní sadu souborů a diagramy `graphs/*.ttrg` najdete ve složce [`examples/`](https://github.com/BoraPerusic/modeler/tree/main/docs/manual/cs/examples).
