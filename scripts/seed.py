#!/usr/bin/env python3
"""Seed ~50 products via the REST API (so MySQL -> CDC -> Elasticsearch is exercised)."""
import json, sys, urllib.request, urllib.error

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8081"

def call(method, path, body=None):
    req = urllib.request.Request(BASE + path, method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req) as r:
            t = r.read()
            return json.loads(t) if t else None
    except urllib.error.HTTPError as e:
        print("ERR", method, path, e.code, e.read().decode()[:200]); return None

def post(path, body): return call("POST", path, body)

# categories
cats = {}
def cat(code, name, parent=None, desc=""):
    r = post("/api/categories", {"code": code, "name": name, "description": desc or name,
             "parentId": cats.get(parent), "status": "ACTIVE"})
    cats[code] = r["id"]
cat("ELECTRONICS", "Electronics"); cat("SMARTPHONES", "Smartphones", "ELECTRONICS")
cat("LAPTOPS", "Laptops", "ELECTRONICS"); cat("HEADPHONES", "Headphones", "ELECTRONICS")
cat("PLANS", "Plans"); cat("DATA_PLANS", "Data Plans", "PLANS")
cat("FASHION", "Fashion"); cat("SHOES", "Shoes", "FASHION")

# attributes
attrs = {}
def attr(code, name, dtype, unit=None, options=()):
    r = post("/api/attributes", {"code": code, "name": name, "dataType": dtype, "unit": unit, "status": "ACTIVE"})
    attrs[code] = r["id"]
    for v in options:
        post("/api/attributes/options", {"attributeId": r["id"], "value": v, "label": v.title(), "status": "ACTIVE"})
attr("RAM", "RAM", "NUMBER", "GB"); attr("STORAGE", "Storage", "NUMBER", "GB")
attr("COLOR", "Color", "STRING", None, ["BLACK", "BLUE", "WHITE", "SILVER", "RED"])
attr("FIVE_G", "5G Support", "BOOLEAN"); attr("VALIDITY", "Validity", "NUMBER", "days")
attr("DATA_LIMIT", "Data Limit", "NUMBER", "GB"); attr("BRAND", "Brand", "STRING")

for c, a, req in [("SMARTPHONES","RAM",True),("SMARTPHONES","STORAGE",True),("SMARTPHONES","COLOR",False),
        ("SMARTPHONES","FIVE_G",False),("SMARTPHONES","BRAND",False),("LAPTOPS","RAM",True),
        ("LAPTOPS","STORAGE",True),("LAPTOPS","BRAND",False),("HEADPHONES","COLOR",False),
        ("HEADPHONES","BRAND",False),("DATA_PLANS","VALIDITY",True),("DATA_PLANS","DATA_LIMIT",True),
        ("SHOES","COLOR",False),("SHOES","BRAND",False)]:
    post("/api/attributes/category", {"categoryId": cats[c], "attributeId": attrs[a], "isRequired": req, "status": "ACTIVE"})

# products: (sku, name, desc, category, price, {attr: value})
P = []
phones = [("Nova X","Apple",79999,8,128,"BLACK",True),("Nova X Pro","Apple",99999,12,256,"SILVER",True),
 ("Galaxy Wave S","Samsung",69999,8,256,"BLUE",True),("Galaxy Wave Ultra","Samsung",119999,12,512,"BLACK",True),
 ("Pixel Spark 8","Google",64999,8,128,"WHITE",True),("Pixel Spark 8 Pro","Google",89999,12,256,"BLACK",True),
 ("OnePlus Nord Lite","OnePlus",24999,8,128,"BLUE",True),("OnePlus 12R","OnePlus",39999,12,256,"SILVER",True),
 ("Redmi Note Max","Xiaomi",17999,6,128,"RED",False),("Redmi Note Pro","Xiaomi",22999,8,128,"BLACK",True),
 ("Realme Narzo 60","Realme",15999,6,64,"BLUE",False),("Moto Edge 40","Motorola",29999,8,256,"WHITE",True),
 ("Nothing Phone 2","Nothing",44999,12,256,"WHITE",True),("Vivo V29","Vivo",32999,8,128,"BLACK",True),
 ("Oppo Reno 11","Oppo",34999,8,256,"SILVER",True)]
for i,(n,b,p,ram,st,col,g) in enumerate(phones,1):
    P.append((f"PH-{i:03d}", f"{n} Smartphone", f"{b} {n} smartphone with {ram}GB RAM and {st}GB storage", "SMARTPHONES", p,
              {"RAM":ram,"STORAGE":st,"COLOR":col,"FIVE_G":g,"BRAND":b}))
laps = [("MacBook Air M3","Apple",114999,16,512),("MacBook Pro 14","Apple",199999,32,1024),("ThinkPad X1 Carbon","Lenovo",154999,16,512),
 ("IdeaPad Slim 5","Lenovo",62999,16,512),("XPS 13","Dell",129999,16,512),("Inspiron 15","Dell",54999,8,512),
 ("Pavilion Aero","HP",69999,16,512),("Spectre x360","HP",149999,32,1024),("ROG Zephyrus G14","Asus",164999,32,1024),
 ("Vivobook 16","Asus",48999,8,512)]
for i,(n,b,p,ram,st) in enumerate(laps,1):
    P.append((f"LP-{i:03d}", f"{n} Laptop", f"{b} {n} laptop with {ram}GB RAM and {st}GB SSD", "LAPTOPS", p,
              {"RAM":ram,"STORAGE":st,"BRAND":b}))
hp = [("WH-1000XM5","Sony",29990,"BLACK"),("WF-1000XM5","Sony",24990,"SILVER"),("QuietComfort Ultra","Bose",35999,"WHITE"),
 ("AirPods Pro 2","Apple",24900,"WHITE"),("Buds3 Pro","Samsung",17999,"SILVER"),("Rockerz 550","boAt",1999,"BLACK"),
 ("Airdopes 141","boAt",1299,"BLUE"),("Tune 760NC","JBL",6999,"BLUE"),("Live 770NC","JBL",8999,"BLACK"),
 ("Momentum 4","Sennheiser",34990,"BLACK")]
for i,(n,b,p,col) in enumerate(hp,1):
    P.append((f"HP-{i:03d}", f"{n} Headphones", f"{b} {n} wireless noise cancelling headphones", "HEADPHONES", p,
              {"COLOR":col,"BRAND":b}))
plans = [("Daily 1.5GB",1.5,28,239),("Daily 2GB",2,28,299),("Monthly 56GB",56,28,479),("Monthly 84GB",84,28,719),
 ("Quarterly 168GB",168,84,859),("Annual 912GB",912,365,2999),("Starter Pack",10,7,99),("Unlimited Max",300,56,999)]
for i,(n,d,v,p) in enumerate(plans,1):
    P.append((f"DP-{i:03d}", f"{n} Data Plan", f"{n} data plan with {d}GB data valid for {v} days", "DATA_PLANS", p,
              {"DATA_LIMIT":d,"VALIDITY":v}))
shoes = [("Air Zoom Runner","Nike",8995,"BLACK"),("Ultraboost Light","Adidas",15999,"WHITE"),("Gel Kayano","Asics",13999,"BLUE"),
 ("RS-X Sneakers","Puma",6999,"RED"),("Classic Leather","Reebok",5499,"WHITE"),("Fresh Foam 880","New Balance",10999,"BLUE期".replace("期",""))]
for i,(n,b,p,col) in enumerate(shoes,1):
    P.append((f"SH-{i:03d}", f"{n} Shoes", f"{b} {n} running shoes", "SHOES", p, {"COLOR":col,"BRAND":b}))

ok = 0
for sku,name,desc,c,price,av in P:
    r = post("/api/products", {"categoryId": cats[c], "sku": sku, "name": name, "description": desc, "status": "ACTIVE"})
    if not r: continue
    pid = r["id"]
    post("/api/prices", {"productId": pid, "amount": price, "currency": "INR"})
    for code, v in av.items():
        body = {"productId": pid, "attributeId": attrs[code]}
        if isinstance(v, bool): body["booleanValue"] = v
        elif isinstance(v, (int, float)): body["numberValue"] = float(v)
        else: body["stringValue"] = v
        post("/api/product-attributes", body)
    ok += 1
print(f"seeded {ok}/{len(P)} products")
