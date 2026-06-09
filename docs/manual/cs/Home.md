# Modelovací jazyk TTR — uživatelská příručka

TTR (Tatrman) je deklarativní jazyk pro popis datového modelu z několika úhlů zároveň: fyzické databáze, konceptuálních entit, které za ní stojí, a mapování, které obě roviny propojuje. Pokud znáte SQL, ale nikdy jste nesestavovali formální model, je tato příručka psaná právě pro vás.

Tato wiki je uspořádaná jako krátký kurz. Úvodní stránky budují mentální model a provedou vás prvním souborem; prostřední stránky popisují jednotlivé části jazyka; závěrečné stránky se věnují organizaci větších modelů, nástrojům v editoru a kompletní referenci.

## Začínáme

1. [Úvod](01-uvod.md) — co TTR je, co nahrazuje a jak číst tuto příručku.
2. [TTR pro uživatele SQL](02-ttr-pro-sql.md) — jedna myšlenka, po které vše ostatní zapadne.
3. [YAML vs TTR](03-yaml-vs-ttr.md) — pro čtenáře přicházející od starších YAML modelů.
4. [Váš první model](04-prvni-model.md) — funkční soubor během pár minut.

## Jazyk

5. [Základy syntaxe](05-zaklady-syntaxe.md) — `schema`, `def`, vlastnosti, typy, hodnoty.
6. [Schéma DB](06-db-schema.md) — tabulky, sloupce, klíče, indexy, cizí klíče.
7. [Schéma ER](07-er-schema.md) — entity, atributy, relace.
8. [Mapování](08-mapovani.md) — propojení ER a DB, od nejjednoduššího případu výš.
9. [CNC role](09-cnc-role.md) — faktová, dimenze a zbytek slovníku datového skladu.

## Organizace větších modelů

10. [Balíčky a importy](10-balicky-a-importy.md) — rozdělení modelu do souborů a složek.
11. [Grafy a diagramy](11-grafy.md) — kurátorované pohledy `.ttrg`.
12. [Dotazy a procedury](12-dotazy-a-procedury.md) — definice `query` a `procedure`.

## Nástroje

13. [Práce ve VS Code](13-vscode.md) — průběžná kontrola, zvýrazňování, navigace. To, co YAML nikdy nedokázal.

## Reference

14. [Referenční příručka](14-reference.md) — všechny druhy definic, typový systém, katalog diagnostik, tahák gramatiky a kompletní příklad modelu.

---

Kompletní, funkční ukázkový model najdete ve složce [`examples/`](examples/). Každý úryvek kódu v této příručce z něj pochází.
