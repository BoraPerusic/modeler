# Váš první model

Tato stránka vám během pár minut dostane funkční soubor TTR před oči. Namodelujeme jednu fyzickou tabulku — zatím nic konceptuálního — aby vše zůstalo blízko SQL. Pozdější stránky přidají konceptuální a mapovací vrstvu.

## Založte projekt

Projekt TTR je jen složka se souborem manifestu jménem `modeler.toml` v kořeni. Vytvořte složku a vložte do ní toto:

```toml
# modeler.toml
[project]
name = "df-erp-mini"

[language]
preferred = "cs"

[schemas]
declared = ["db", "er", "map"]
namespaces = { db = "dbo", er = "entity", map = "er2db" }

[stock]
load = ["cnc-roles"]
```

Manifest říká nástrojům, že tato složka je kořenem modelu, která schémata hodláte používat a jaký je výchozí jmenný prostor pro každé z nich. `[stock] load = ["cnc-roles"]` zpřístupní standardní role datového skladu (`fact`, `dimension`, …). Manifest celý popisuje stránka [Balíčky a importy](10-balicky-a-importy.md); zatím ho jen zkopírujte.

## Napište tabulku

Vedle manifestu vytvořte soubor `produkty.ttr`:

```ttr
schema db namespace dbo

def table QSKUPZBOZI_DF {
    description: "Evidence produktů a jejich vlastností.",
    primaryKey: ["IDSKUPZBOZI"],
    columns: [
        def column IDSKUPZBOZI   { type: int, isKey: true, description: "Unikátní identifikátor produktu" },
        def column KOD_SKUPZBOZI { type: text, optional: true, indexed: true, description: "Unikátní kód produktu" },
        def column NAZEV_SKUPZBOZI { type: text, optional: true, description: "Obchodní název produktu" }
    ]
}
```

Čtěte shora dolů:

- `schema db namespace dbo` — vše níže je součástí **fyzického** pohledu, ve jmenném prostoru `dbo`. Tento řádek je TTR obdobou věty „toto jsou skutečné databázové objekty ve schématu `dbo`“.
- `def table QSKUPZBOZI_DF { … }` — definuje tabulku jménem `QSKUPZBOZI_DF`. `def` uvozuje každou definici v TTR; slovo za ním (`table`) je *druh*.
- `primaryKey: ["IDSKUPZBOZI"]` — pojmenuje sloupec(e) klíče.
- Každý `def column …` uvnitř `columns: [ … ]` je sloupec. `type` je datový typ; `optional: true` znamená nullovatelný (sloupce **nejsou** nullovatelné ve výchozím stavu — opak SQL); `isKey: true` značí klíčový sloupec; `indexed: true` si vyžádá index.

To je úplný a platný soubor TTR. Otevřete složku ve VS Code s nainstalovaným rozšířením TTR a dostanete zvýraznění syntaxe, přehled (outline) tabulky a sloupců a průběžnou kontrolu chyb při psaní.

## Přidejte cizí klíč

Do téhož souboru přidejte druhou tabulku a cizí klíč:

```ttr
def table QZBOZI_DF {
    description: "Evidence všech artiklů a jejich vlastností.",
    primaryKey: ["IDZBOZI"],
    columns: [
        def column IDZBOZI     { type: int, isKey: true },
        def column NAZEV_ZBOZI { type: text, optional: true },
        def column IDSKUPZBOZI { type: int, optional: true, indexed: true }
    ]
}

def fk fk_artikl_produkt {
    description: "Artikl odkazuje na nadřazený produkt.",
    from: [db.dbo.QZBOZI_DF.IDSKUPZBOZI],
    to: [db.dbo.QSKUPZBOZI_DF.IDSKUPZBOZI]
}
```

`def fk` pojmenovává vztah explicitně (na rozdíl od inline SQL `REFERENCES`) a ukazuje na sloupce jejich **plně kvalifikovanou cestou**: `db.dbo.QZBOZI_DF.IDSKUPZBOZI` se čte jako *schéma `db`, jmenný prostor `dbo`, tabulka `QZBOZI_DF`, sloupec `IDSKUPZBOZI`*. `from` a `to` jsou seznamy, protože cizí klíč může pokrývat více sloupců. Pokud zde sloupec překlepnete, editor ho okamžitě podtrhne — to resolver kontroluje vaši referenci.

## Co jste se právě naučili

Napsali jste fyzické tabulky, klíče a cizí klíč — část TTR ve tvaru SQL. Konceptuální (`er`) ani mapovací (`map`) vrstvy jste se zatím nedotkli, a to nevadí: model jen s `db` je naprosto platný a už teď užitečný pro diagramy a dokumentaci.

Odsud dál:

- [Základy syntaxe](05-zaklady-syntaxe.md) vysvětlují interpunkční pravidla (`:` vs `=`, řetězce, seznamy, typy), která jste opisovali.
- [Schéma DB](06-db-schema.md) pokrývá zbytek fyzických druhů — pohledy, indexy, omezení.
- [Schéma ER](07-er-schema.md) zavádí konceptuální stranu, kde TTR začíná dělat věci, které SQL neumí.
