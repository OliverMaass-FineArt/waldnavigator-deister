import hashlib,pathlib,sys,zipfile
apk=pathlib.Path(sys.argv[1]); root=pathlib.Path(__file__).resolve().parents[1]/'app/src/main/assets'
with zipfile.ZipFile(apk) as z:
    assert 'classes.dex' in z.namelist()
    for name in ['biotope.json','offline-map.json','metadata.json','pruefbericht.json']:
        assert z.read('assets/'+name)==(root/name).read_bytes(),name
print('APK assets byte-identical; SHA256:',hashlib.sha256(apk.read_bytes()).hexdigest())
