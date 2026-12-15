"""Validate the immutable inputs and export a JVM fixture; no dependencies."""
import collections, hashlib, json, math, pathlib, re, sys, xml.etree.ElementTree as ET
root = pathlib.Path(__file__).resolve().parents[1]
assets = root / 'app/src/main/assets'
read = lambda name: json.loads((assets/name).read_text(encoding='utf-8'))
b, m, meta = read('biotope.json'), read('offline-map.json'), read('metadata.json')
source = root/'quellen/ruhevis.htm'
assert hashlib.sha256(source.read_bytes()).hexdigest() == meta['source_sha256']
assert hashlib.sha256((assets/'biotope.json').read_bytes()).hexdigest() == meta['data_sha256']
pattern = r'Baum\s+([A-Z0-9]+)\s+<[^>]*RfDeister_([A-Z0-9]+)\.pdf>\s+([^\t\r\n]+)\s+([0-9]+,[0-9]+)\s+([0-9]+,[0-9]+)'
rows = re.findall(pattern, source.read_text(encoding='utf-8'))
assert len(rows) == len(b) == 3072, (len(rows),len(b))
orig = {i:(species.strip(),float(x.replace(',','.')),float(y.replace(',','.'))) for i,j,species,x,y in rows if i==j}
assert len(orig)==3072 and len({t['id'] for t in b})==3072
assert set(orig)==set(meta['source_ids'])=={t['id'] for t in b}
for t in b:
    assert orig[t['id']]==(t['species'],t['gk_easting'],t['gk_northing']), t['id']
    assert 52.23 < t['latitude'] < 52.25 and 9.61 < t['longitude'] < 9.64
assert {'158A','222A','741A','2233B',*(f'R{i}' for i in range(1,13))} <= set(orig)
assert {str(i) for i in range(1,3059)} - set(orig) == {'1407','3057'}
assert dict(collections.Counter(t['species'] for t in b))==meta['species_counts']
osm = ET.parse(root/'quellen/deister.osm').getroot()
ns={n.attrib['id']:(float(n.attrib['lon']),float(n.attrib['lat'])) for n in osm.findall('node')}
ways={w.attrib['id']:w for w in osm.findall('way')}
assert len(ns)==1363 and len(ways)==132
G=m['graph']; nodes=G['nodes']; edges=G['edges']; assert len(nodes)==478 and len(edges)==501
for n,coords in nodes.items(): assert tuple(coords)==ns[n]
# Prove every routable edge is adjacent in its original OSM way, not a synthetic link.
for e in edges:
    refs=[n.attrib['ref'] for n in ways[e['way']].findall('nd')]
    assert any((e['a'],e['b'])==(a,z) for a,z in zip(refs,refs[1:])), e
    assert e['a'] in nodes and e['b'] in nodes and e['length']>0 and (e['forward'] or e['backward'])
    assert math.isfinite(e['length'])
for f in m['paths']['features']:
    w=ways[f['properties']['osm_id']]
    assert [tuple(p) for p in f['geometry']['coordinates']]==[ns[n.attrib['ref']] for n in w.findall('nd')]
parking=[p['geometry']['coordinates'] for p in m['points']['features'] if p['properties'].get('amenity')=='parking']
assert len(parking)==2
with open(sys.argv[1],'w',encoding='utf-8') as out:
    ids={k:i for i,k in enumerate(nodes)}
    for p in nodes.values(): print('N',*p,sep='\t',file=out)
    for e in edges: print('E',ids[e['a']],ids[e['b']],e['length'],str(e['forward']).lower(),str(e['backward']).lower(),sep='\t',file=out)
    for t in b: print('T',t['id'],t['longitude'],t['latitude'],sep='\t',file=out)
    for p in parking: print('P',*p,sep='\t',file=out)
print('Datenprüfung: 3.072 Originaleinträge einzeln abgeglichen; 501 reale OSM-Segmente; 72 Wegobjekte.')
