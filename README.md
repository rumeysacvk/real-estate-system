# Real Estate System

A command-driven listing system in Java, built on data structures written from scratch.

Built in Fall 2026 for CMPE 250 (Data Structures and Algorithms) at Boğaziçi University.

## Data structures

- **Treap** ordered by price, size and listing time. Each node stores the minimum size, maximum size and total price of its subtree, so searches and price sums can skip whole branches.
- **Hash table** with separate chaining and resizing, for finding listings and searches by ID.

## Commands

| Command | Action |
|---|---|
| `Add <id> <price> <size>` | Add a listing |
| `Remove <id>` | Remove a listing |
| `Update <id> <price>` | Change the price |
| `Search <searchId> <maxPrice> <minSize> <count>` | List the best matches |
| `Buy <searchId> <index>` | Buy a house from a search result (index starts at 0) |
| `Close <searchId>` | Close a search |
| `Count` | Number of active listings |
| `TotalPrice <maxPrice> <minSize>` | Total price of matching listings |

Search results are grouped in this order:

1. `P1`: within budget and large enough
2. `P2`: within budget but too small
3. `P3`: over budget but large enough
4. `P4`: neither

A house can only be bought if it has not been sold, removed or repriced since the search.

## Run

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main input.txt output.txt
```

Example input:

```text
Add h1 100 50
Add h2 200 80
Add h3 150 90
Search s1 160 60 3
Buy s1 0
TotalPrice 300 10
```
