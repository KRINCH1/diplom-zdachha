param(
    [string]$SourcePath,
    [string]$TranslationPath = 'D:\book-diplom\translation_es_map.json',
    [string]$OutputPath
)

function Normalize-Text([string]$Text) {
    if ($null -eq $Text) {
        return ''
    }

    return (($Text -replace "[`r`n`a]+", ' ') -replace '\s+', ' ').Trim()
}

if (-not $SourcePath) {
    throw 'SourcePath is required.'
}

if (-not $OutputPath) {
    throw 'OutputPath is required.'
}

Copy-Item -LiteralPath $SourcePath -Destination $OutputPath -Force

$translationData = Get-Content -LiteralPath $TranslationPath -Raw -Encoding UTF8 | ConvertFrom-Json
$translationMap = @{}

foreach ($item in $translationData.translations) {
    $translationMap[[int]$item.idx] = [string]$item.translated
}

$word = $null
$doc = $null
$tocEntries = $null

try {
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $doc = $word.Documents.Open($OutputPath)

    $idx = 0
    $updated = 0

    foreach ($paragraph in $doc.Paragraphs) {
        $idx++
        if ($translationMap.ContainsKey($idx)) {
            $range = $paragraph.Range.Duplicate
            $range.End = $range.End - 1
            $range.Text = $translationMap[$idx]
            $updated++
        }
    }

    $doc.Content.LanguageID = 3082

    $actualHeadings = New-Object System.Collections.Generic.List[object]
    foreach ($paragraph in $doc.Paragraphs) {
        $text = Normalize-Text $paragraph.Range.Text
        if (-not $text) {
            continue
        }

        $outline = [int]$paragraph.OutlineLevel
        if ($outline -eq 1 -or $outline -eq 2) {
            $actualHeadings.Add([pscustomobject]@{
                Text = $text
                Page = [int]$paragraph.Range.Information(1)
            })
        }
    }

    $tocStart = $null
    for ($i = 1; $i -le $doc.Paragraphs.Count; $i++) {
        $text = Normalize-Text $doc.Paragraphs.Item($i).Range.Text
        if ($text -eq 'Contenido') {
            $tocStart = $i
            break
        }
    }

    $tocMatched = 0
    if ($null -ne $tocStart -and $actualHeadings.Count -gt 0) {
        $tocEntries = New-Object System.Collections.Generic.List[object]
        for ($i = $tocStart + 1; $i -le $doc.Paragraphs.Count; $i++) {
            $paragraph = $doc.Paragraphs.Item($i)
            $text = Normalize-Text $paragraph.Range.Text
            if (-not $text) {
                continue
            }

            $outline = [int]$paragraph.OutlineLevel
            if ($outline -eq 1 -or $outline -eq 2) {
                break
            }

            if ($text -match '\d+$') {
                $tocEntries.Add($paragraph)
            }
        }

        $limit = [Math]::Min($tocEntries.Count, $actualHeadings.Count)
        for ($i = 0; $i -lt $limit; $i++) {
            $paragraph = $tocEntries[$i]
            $page = $actualHeadings[$i].Page
            $text = Normalize-Text $paragraph.Range.Text
            $newText = [regex]::Replace($text, '\d+$', [string]$page)
            $range = $paragraph.Range.Duplicate
            $range.End = $range.End - 1
            $range.Text = $newText
        }
        $tocMatched = $limit
    }

    $pageCount = $doc.ComputeStatistics(2)
    $doc.Save()

    [pscustomobject]@{
        OutputPath = $OutputPath
        UpdatedParagraphs = $updated
        PageCount = $pageCount
        TocEntriesMatched = $tocMatched
    } | ConvertTo-Json -Compress
}
finally {
    if ($doc -ne $null) {
        $doc.Close()
    }

    if ($word -ne $null) {
        $word.Quit()
    }
}
