param(
    [string]$Keystore = "C:\OfflinePrayersTimeWidget\release.keystore",
    [string]$Alias = "release"
)
$ErrorActionPreference = "Stop"
$p = "C:\OfflinePrayersTimeWidget"
$bt = "C:\Android\build-tools\34.0.0"
$jar = "C:\Android\platforms\android-34\android.jar"
$jdk = "C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot\bin"
$bundletool = "C:\Android\cmdline-tools\bundletool-all.jar"
$tmp = "$p\build_aab"
$aab = "$p\OfflinePrayersTimeWidget.aab"

Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item $aab -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path "$tmp\compiled_res", "$tmp\obj", "$tmp\dex", "$tmp\proto", "$tmp\mod\manifest", "$tmp\mod\dex" -Force | Out-Null

& "$bt\aapt2.exe" compile --dir "$p\res" -o "$tmp\compiled_res\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

& "$bt\aapt2.exe" link --proto-format -o "$tmp\proto.apk" -I $jar --manifest "$p\AndroidManifest.xml" --java "$p\src" -R "$tmp\compiled_res\res.zip" --auto-add-overlay
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

$srcs = Get-ChildItem "$p\src" -Recurse -Filter *.java | ForEach-Object FullName
& "$jdk\javac.exe" -encoding UTF-8 --release 8 -cp $jar -d "$tmp\obj" $srcs
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

$cls = Get-ChildItem "$tmp\obj" -Recurse -Filter *.class | ForEach-Object FullName
& "$bt\d8.bat" --min-api 24 --lib $jar --output "$tmp\dex" $cls
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::ExtractToDirectory("$tmp\proto.apk", "$tmp\proto")
Move-Item "$tmp\proto\AndroidManifest.xml" "$tmp\mod\manifest\AndroidManifest.xml"
Move-Item "$tmp\proto\resources.pb" "$tmp\mod\resources.pb"
if (Test-Path "$tmp\proto\res") { Move-Item "$tmp\proto\res" "$tmp\mod\res" }
Copy-Item "$tmp\dex\classes.dex" "$tmp\mod\dex\classes.dex"

Push-Location "$tmp\mod"; & "$jdk\jar.exe" cMf "$tmp\base.zip" .; Pop-Location
& "$jdk\java.exe" -jar $bundletool build-bundle --modules="$tmp\base.zip" --output="$aab"
if ($LASTEXITCODE -ne 0) { throw "bundletool failed" }

& "$jdk\jarsigner.exe" -verbose -sigalg SHA256withRSA -digestalg SHA-256 -keystore $Keystore $aab $Alias
if ($LASTEXITCODE -ne 0) { throw "jarsigner failed" }

& "$jdk\jarsigner.exe" -verify -verbose -certs $aab
if ($LASTEXITCODE -ne 0) { throw "jarsigner verify failed" }

Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
Get-Item $aab | Select-Object Name, Length, LastWriteTime