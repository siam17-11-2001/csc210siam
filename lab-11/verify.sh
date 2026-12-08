#!/bin/bash
set -eu
for name in evolution scarce crossover reload; do
  awk -F, 'NR==1 {if ($1!="turn" || $2!="population" || NF!=9) exit 1; next}
    {if (NF!=9 || $1!=NR-2 || $2<=0) exit 1
     for(i=1;i<=9;i++) if($i !~ /^[0-9]+([.][0-9]+)?$/) exit 1}
    END {if(NR!=602) exit 1}' "$name.csv"
done
test -s sidebar.png
test -s OBSERVATIONS.md
echo "Four 600-turn logs and supporting files present."
