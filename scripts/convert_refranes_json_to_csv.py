#!/usr/bin/env python3
"""
Script para convertir refranes_aggregate.json en refranes_aggregate.csv
Ejecutar desde la raíz del repo (necesita Python 3).
Genera: refranes_aggregate.csv con columnas: id,refran,significado,tipo,source
"""
import json
import csv

INPUT = "refranes_aggregate.json"
OUTPUT = "refranes_aggregate.csv"

def normalize(s):
    if s is None:
        return ""
    return s.replace('\n', ' ').strip()

with open(INPUT, 'r', encoding='utf-8') as f:
    data = json.load(f)

with open(OUTPUT, 'w', encoding='utf-8', newline='') as f:
    writer = csv.writer(f)
    writer.writerow(['id','refran','significado','tipo','source'])
    for item in data:
        _id = item.get('id','')
        refran = normalize(item.get('refran',''))
        significado = normalize(item.get('significado',''))
        tipo = item.get('tipo','') or item.get('tipo','')
        source = item.get('source','cesargdm')
        writer.writerow([_id, refran, significado, tipo, source])

print(f"Wrote {len(data)} rows to {OUTPUT}")
