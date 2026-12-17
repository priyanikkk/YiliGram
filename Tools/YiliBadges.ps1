param(
 [ValidateSet('list','grant','revoke','publish','menu')][string]$Action='list',
 [long]$TelegramId,
 [string]$Number
)
$ErrorActionPreference='Stop'
if($Action -eq 'menu'){
 while($true){
  Write-Host "`nYiliGram | 1. Выдать   2. Отозвать   3. Список   4. Опубликовать   0. Выход"
  try {
   switch(Read-Host 'Выберите действие'){
    '1' {$who=Read-Host 'Telegram ID'; $serial=Read-Host 'Серийный номер (от 1)'; & $PSCommandPath grant $who $serial}
    '2' {$who=Read-Host 'Telegram ID для отзыва'; & $PSCommandPath revoke $who}
    '3' {& $PSCommandPath list}
    '4' {if((Read-Host 'Опубликовать подписанные хеши и номера на GitHub? Введите ДА') -eq 'ДА'){& $PSCommandPath publish}}
    '0' {return}
   }
  } catch {Write-Host $_.Exception.Message -ForegroundColor Red}
 }
}
$root=Join-Path $env:LOCALAPPDATA 'YiliGram\BadgeAdmin'
[void][IO.Directory]::CreateDirectory($root)
$file=Join-Path $root 'badges.json'
$utf8=[Text.UTF8Encoding]::new($false)
$owner='707f0dca0909597e8156494fa4c567a89bf56f6403973e9cb70745661e3b3efd'
function Get-YiliIdentity([long]$Id){
 $h=[Security.Cryptography.SHA256]::Create()
 try{return [BitConverter]::ToString($h.ComputeHash($utf8.GetBytes("YiliGram/v1/$Id"))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}
}
$key=[Security.Cryptography.CngKey]::Open('YiliGram.Badges.v1')
$rsa=[Security.Cryptography.RSACng]::new($key)
$algo=[Security.Cryptography.HashAlgorithmName]::SHA256
$pad=[Security.Cryptography.RSASignaturePadding]::Pkcs1
$rows=@{}
$rows[$owner]='0'
$rev=0L
if(Test-Path -LiteralPath $file){
 $envelope=Get-Content -LiteralPath $file -Raw -Encoding UTF8|ConvertFrom-Json
 $bytes=[Convert]::FromBase64String($envelope.payload)
 if(!$rsa.VerifyData($bytes,[Convert]::FromBase64String($envelope.signature),$algo,$pad)){throw 'Invalid registry signature'}
 $body=$utf8.GetString($bytes)|ConvertFrom-Json
 $rev=[long]$body.revision
 foreach($entry in $body.badges.PSObject.Properties){$rows[$entry.Name]=[string]$entry.Value}
}
$labelsFile=Join-Path $root 'local-users.json'
$labels=@{}
if(Test-Path -LiteralPath $labelsFile){
 $local=Get-Content -LiteralPath $labelsFile -Raw -Encoding UTF8|ConvertFrom-Json
 foreach($entry in $local.PSObject.Properties){$labels[$entry.Name]=$entry.Value}
}
if($Action -eq 'list'){
 $rows.GetEnumerator()|ForEach-Object {
  $who=if($_.Name -eq $owner){'Owner'}elseif($labels.ContainsKey($_.Name)){$labels[$_.Name]}else{$_.Name}
  [pscustomobject]@{TelegramId=$who;Number=$_.Value}
 }|Sort-Object {$_.Number.Length},Number|Format-Table -AutoSize
 return
}
if($Action -eq 'publish'){
 if(!(Test-Path -LiteralPath $file)){throw 'No signed changes to publish'}
 $gh='C:\tools\gh\bin\gh.exe'
 $api='repos/priyanikkk/YiliGram/contents/.github/yili-badges.json'
 $request=@{message='Update signed YiliGram badge registry';content=[Convert]::ToBase64String([IO.File]::ReadAllBytes($file));branch='main'}
 $remote=& $gh api $api 2>$null
 if($LASTEXITCODE -eq 0){
  $old=$remote|ConvertFrom-Json
  $request.sha=$old.sha
  $previous=$utf8.GetString([Convert]::FromBase64String($old.content))|ConvertFrom-Json
  $prior=$utf8.GetString([Convert]::FromBase64String($previous.payload))|ConvertFrom-Json
  if([long]$prior.revision -ge $rev){throw 'Already published or newer registry on GitHub'}
 }elseif("$remote" -notmatch '404|Not Found'){throw 'Cannot check remote registry'}
 $request|ConvertTo-Json -Compress|& $gh api -X PUT $api --input - --jq .commit.html_url
 if($LASTEXITCODE){throw 'Publish failed'}
 return
}
if($TelegramId -le 0){throw 'Positive Telegram ID required'}
$id=Get-YiliIdentity $TelegramId
if($id -eq $owner){throw 'Owner always has #0'}
if($Action -eq 'grant'){
 if($Number -cnotmatch '^[1-9][0-9]*$'){throw 'Enter a positive decimal serial. #0 is reserved.'}
 if($rows.ContainsValue($Number)){throw 'Number already assigned'}
 if($rows.ContainsKey($id)){throw 'Revoke the existing badge first'}
 $rows[$id]=$Number
 $labels[$id]=[string]$TelegramId
}else{
 if(!$rows.ContainsKey($id)){throw 'Badge not found'}
 $rows.Remove($id)
 $labels.Remove($id)
}
$rev=[Math]::Max($rev+1,[DateTime]::UtcNow.Ticks)
$bytes=$utf8.GetBytes((@{revision=$rev;badges=$rows}|ConvertTo-Json -Compress))
$signed=@{payload=[Convert]::ToBase64String($bytes);signature=[Convert]::ToBase64String($rsa.SignData($bytes,$algo,$pad))}|ConvertTo-Json -Compress
if($signed.Length -gt 950000){throw 'Registry too large'}
[IO.File]::WriteAllText("$file.tmp",$signed,$utf8)
if(Test-Path -LiteralPath $file){[IO.File]::Replace("$file.tmp",$file,"$file.bak")}else{[IO.File]::Move("$file.tmp",$file)}
[IO.File]::WriteAllText($labelsFile,($labels|ConvertTo-Json -Compress),$utf8)
"Saved $Action for $TelegramId. Run publish to sync."
