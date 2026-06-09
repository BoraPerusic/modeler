# Mapování

Mapování je to, co dělá z TTR víc než dva nepropojené obrázky. Říká, přesně a kontrolovatelně, že *tato* obchodní entita je uložena v *oné* tabulce a *tento* atribut je *oním* sloupcem. Začneme jednoduchým případem — který vypadá hodně jako starší YAML — a pak ukážeme obecný tvar pro chvíle, kdy je realita spletitější.

## Myšlenka

Po stránkách [ER](07-er-schema.md) a [DB](06-db-schema.md) máte dva paralelní popisy:

```
er.entity.artikl              db.dbo.QZBOZI_DF
  ├─ id_artiklu                 ├─ IDZBOZI
  ├─ kód_artiklu                ├─ KOD_ZBOZI
  └─ název_artiklu              └─ NAZEV_ZBOZI
```

Zatím nic nespojuje `artikl.id_artiklu` s `QZBOZI_DF.IDZBOZI`. Mapování ty šipky kreslí. Jakmile jsou nakreslené, nástroje vám umějí říct, že je mapování úplné, zachytit přejmenování sloupce, které ho rozbije, a sledovat ho přes „přejít na definici“.

## Jednoduchý případ: inline mapování

Pro běžnou situaci — jedna entita, jedna tabulka; jeden atribut, jeden sloupec — můžete mapování nechat **přímo na entitě a jejích atributech**, přesně tam, kde ho držel starší YAML. Tabulka sedí na entitě; každý atribut pojmenuje svůj sloupec.

```ttr
schema er namespace entity

def entity artikl {
    nameAttribute: název_artiklu,
    mapping: { target: { table: db.dbo.QZBOZI_DF } },
    attributes: [
        def attribute id_artiklu    { type: int, isKey: true, mapping: { target: { column: db.dbo.QZBOZI_DF.IDZBOZI } } },
        def attribute kód_artiklu   { type: text, optional: true, mapping: KOD_ZBOZI },
        def attribute název_artiklu { type: text, optional: true, mapping: NAZEV_ZBOZI }
    ]
}
```

Pracují tu dvě zkratky:

- Na entitě `mapping: { target: { table: db.dbo.QZBOZI_DF } }` říká „tato entita je uložena v `QZBOZI_DF`“.
- Na atributu je `mapping: KOD_ZBOZI` nejkratší tvar: holý název sloupce, rozluštěný vůči namapované tabulce entity. `mapping: { target: { column: db.dbo.QZBOZI_DF.IDZBOZI } }` je explicitní obdoba. Holý tvar použijte, když sloupec žije v tabulce vlastní entity; explicitní tvar, když potřebujete plnou cestu.

Pokud migrujete z YAML, je tohle tvar, po kterém sáhnout nejdřív. Nese stejnou informaci na stejném místě, plus editor teď kontroluje každý název sloupce.

## Inline mapování relace

Relace může pojmenovat cizí klíč, který ji realizuje, inline:

```ttr
def relation artikl_produkt {
    from: er.entity.artikl,
    to: billing.products.er.entity.produkt,
    cardinality: { from: "0..*", to: "0..1" },
    mapping: { fk: db.dbo.fk_artikl_produkt }
}
```

Tím se konceptuální vztah svazuje s fyzickým `fk`, který ho vynucuje.

## Obecný případ: schéma `map`

Inline mapování předpokládá čistou korespondenci jedna ku jedné. Reálné systémy ji porušují neustále: atribut pochází ze spojené tabulky, dvě entity sdílejí jednu tabulku odlišenou příznakem, fyzický sloupec živí dva atributy. Pro tyto případy má TTR vyhrazené schéma `map`, jehož definice jsou **samostatné**, takže mapování už není přišpendlené k jedné entitě nebo jednomu atributu.

Totéž mapování artiklu, zapsané obecným způsobem:

```ttr
schema map

def er2db_entity artikl {
    entity: er.entity.artikl,
    target: { table: db.dbo.QZBOZI_DF }
}

def er2db_attribute artikl.id_artiklu    { attribute: er.entity.artikl.id_artiklu,    target: { column: db.dbo.QZBOZI_DF.IDZBOZI } }
def er2db_attribute artikl.kód_artiklu   { attribute: er.entity.artikl.kód_artiklu,   target: { column: db.dbo.QZBOZI_DF.KOD_ZBOZI } }
def er2db_attribute artikl.název_artiklu { attribute: er.entity.artikl.název_artiklu, target: { column: db.dbo.QZBOZI_DF.NAZEV_ZBOZI } }
```

Existují tři druhy mapování:

- **`er2db_entity`** — mapuje entitu na tabulku. `entity:` pojmenuje zdroj, `target: { table: … }` cíl.
- **`er2db_attribute`** — mapuje atribut na sloupec. `attribute:` a `target: { column: … }`.
- **`er2db_relation`** — mapuje relaci na cizí klíč. `relation:` a `fk:`.

```ttr
def er2db_relation artikl_produkt {
    relation: er.entity.artikl_produkt,
    fk: db.dbo.fk_artikl_produkt
}
```

Inline tvar a tvar `map` jsou dva zápisy téhož. Inline tvar je syntaktickým cukrem pro tyto definice. Inline volte u jednoduchých modelů jedna ku jedné; schéma `map` volte, když se mapování zkomplikují nebo když prostě chcete mít všechna mapování na jednom místě, odděleně od entit.

> Nemapujte tentýž atribut zároveň inline *i* ve schématu `map` — to je chyba duplicitního mapování. Pro každé mapování zvolte jeden domov.

## Podmíněné mapování: `whereFilter`

Někdy jedna fyzická tabulka stojí za entitou jen pro určité řádky — příznak stavu, sloupec měkkého smazání. `er2db_entity` přijímá `whereFilter`, který omezuje, které řádky k entitě patří:

```ttr
def er2db_entity platný_artikl {
    entity: er.entity.platný_artikl,
    target: { table: db.dbo.QZBOZI_DF },
    whereFilter: { VLPLATI: 1 }
}
```

To vyjadřuje „entita *platný artikl* je tabulka `QZBOZI_DF` filtrovaná na `VLPLATI = 1`“ — něco, co inline tvar říct neumí a co starší YAML dokázal propašovat jen do řetězce `table` jako `"QZBOZI_DF WHERE VLPLATI = 1"`.

## Volba stylu

| Situace | Použijte |
|---|---|
| Jedna entita ↔ jedna tabulka, názvy sedí | inline `mapping:` na entitě + atributech |
| Migrace existujícího YAML modelu | inline `mapping:` (nejbližší obdoba) |
| Atribut pochází z jiné tabulky | schéma `map` (`er2db_attribute`) |
| Entita je filtrovaná podmnožina tabulky | `er2db_entity` s `whereFilter` |
| Chcete všechna mapování v jednom recenzovatelném souboru | schéma `map` |

Ukázkový model drží svá mapování ve vyhrazených souborech `map.ttr` (obecný tvar), aby se dala recenzovat na jednom místě. S ER, DB i MAP v ruce přidává stránka [CNC role](09-cnc-role.md) navrch význam pro datový sklad.
