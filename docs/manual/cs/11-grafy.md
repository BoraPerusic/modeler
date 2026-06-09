# Grafy a diagramy

Model jakékoli velikosti má příliš mnoho objektů, než aby šly zobrazit naráz. **Graf** — soubor `.ttrg` — je kurátorovaný výřez: pojmenovaná, ručně vybraná sada objektů z jednoho schématu, volitelně s uloženými pozicemi, kterou grafický návrhář vykreslí jako diagram. Grafy jsou způsob, jak vytvořit zaměřené, sdílitelné obrázky modelu bez jakéhokoli exportu.

## Co je graf

Soubor `.ttrg` obsahuje právě jeden blok `graph` (nikoli definice `def` — ty žijí v souborech `.ttr`):

```ttr
graph artikl_overview {
  schema: er,
  description: "Artikl a jeho přímé relace",
  tags: ["core-domain", "artikl"],
  objects: [
    billing.invoicing.er.entity.artikl,
    billing.invoicing.er.entity.dobropis,
    billing.invoicing.er.entity.artikl_produkt,
    billing.invoicing.er.entity.artikl_podprodukt,
    billing.products.er.entity.podprodukt_produkt
  ]
}
```

- **`schema`** — povinné. Jeden graf ukazuje jednu perspektivu: graf `er`, nebo graf `db`, nikoli směs.
- **`objects`** — povinné. Seznam plně kvalifikovaných názvů k zahrnutí. Vždy plné cesty, protože graf může čerpat z více balíčků (tento sahá do `billing.invoicing` i `billing.products`).
- **`description`** a **`tags`** — volitelná metadata pro organizaci a vyhledávání grafů.

## Co se vykreslí

Návrhář vykreslí objekt jen tehdy, je-li **uveden v `objects`**. Aby se objevila hrana — relace nebo cizí klíč — musí být v seznamu oba její konce *i* samotný objekt hrany. To je záměrné: graf ukazuje přesně to, co do něj vložíte, bez překvapivých uzlů zatažených přidružením.

V příkladu výše je relace `billing.invoicing.er.entity.artikl_produkt` uvedená vedle obou entit, které spojuje, takže se hrana vykreslí. Vypusťte relaci ze seznamu a obě entity se stále objeví, jen nespojené.

## Rozvržení (layout)

Graf si může pamatovat, kde každý uzel sedí, takže diagram, který uspořádáte, zůstane uspořádaný:

```ttr
graph artikl_overview {
  schema: er,
  objects: [ … ],
  layout: {
    viewport: { zoom: 1.5, panX: 0, panY: 0, displayMode: "with-types" },
    nodes: {
      billing.invoicing.er.entity.artikl: { x: 320, y: 200 },
      billing.invoicing.er.entity.dobropis: { x: 620, y: 200 },
      billing.invoicing.er.entity.artikl_produkt: { x: 320, y: 420 }
    }
  }
}
```

- **`viewport`** — uložené přiblížení a posun, plus `displayMode` (například `"with-types"` pro zobrazení typů atributů na uzlech).
- **`nodes`** — pozice `{ x, y }` na objekt. Objekty bez uložené pozice se umístí automaticky.

`layout` obvykle nepíšete ručně. Diagram uspořádáte v návrháři a ten tyto pozice zapíše zpět do souboru `.ttrg`. Protože výsledkem je prostý text, změny rozvržení se porovnávají (diff) a recenzují jako kterákoli jiná změna — v pull requestu je vidět, že někdo přesunul fakt do středu.

## Grafy vs. model

Graf model referencuje; neobsahuje ho. Objekty žijí v souborech `.ttr` a graf je jen pojmenovává. Takže:

- Úprava entity aktualizuje každý graf, který ji zobrazuje — jediný zdroj pravdy.
- Uvedení názvu, který už neexistuje, v grafu vyvolá varování `graph-object-not-found`, takže zastaralé diagramy vyplavou na povrch místo aby tiše lhaly.
- Smazání grafu zahodí *pohled*, nikdy žádná data modelu.

## Grafy v praxi

Dělejte raději několik malých, účelných grafů než jeden obří: přehled na doménu, hvězdu „jen fakt a jeho dimenze“, čistě fyzický graf `db` pro DBA. Ukázkový model dodává `graphs/all_er.ttrg` jako přehled všech entit a `graphs/artikl_overview.ttrg` jako úzký výřez kolem artiklu; paralelní graf `db` by místo toho vyjmenoval tabulky `billing.*.db.dbo.*` a jejich objekty `fk`.

Soubor `.ttrg`, který drží `def` místo `graph`, nebo soubor `.ttr`, který drží `graph`, je chyba `wrong-file-kind` — oba typy souborů zůstávají oddělené, aby nástroje vždy věděly, zda se dívají na model, nebo na pohled.

Zbývající plocha jazyka — `query` a `procedure` — je popsaná dál, v [Dotazy a procedury](12-dotazy-a-procedury.md).
