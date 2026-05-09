$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.Drawing

function Inch([double]$value) {
    return [double]($value * 72)
}

function OleColor([int]$r, [int]$g, [int]$b) {
    return [System.Drawing.ColorTranslator]::ToOle([System.Drawing.Color]::FromArgb($r, $g, $b))
}

function Set-LineInvisible($shape) {
    $shape.Line.Visible = 0
}

function Set-FillSolid($shape, [int]$color) {
    $shape.Fill.Visible = -1
    $shape.Fill.Solid()
    $shape.Fill.ForeColor.RGB = $color
}

function Add-TextBox {
    param(
        $slide,
        [string]$text,
        [double]$left,
        [double]$top,
        [double]$width,
        [double]$height,
        [int]$fontSize = 20,
        [int]$fontColor,
        [string]$fontName = 'Segoe UI',
        [int]$bold = 0,
        [int]$paragraphAlignment = 1
    )

    $shape = $slide.Shapes.AddTextbox(1, $left, $top, $width, $height)
    $shape.TextFrame.TextRange.Text = $text
    $shape.TextFrame.MarginLeft = 6
    $shape.TextFrame.MarginRight = 6
    $shape.TextFrame.MarginTop = 4
    $shape.TextFrame.MarginBottom = 4
    $shape.TextFrame.WordWrap = -1
    $shape.TextFrame.AutoSize = 0
    $shape.TextFrame.TextRange.Font.Name = $fontName
    $shape.TextFrame.TextRange.Font.Size = $fontSize
    $shape.TextFrame.TextRange.Font.Color.RGB = $fontColor
    $shape.TextFrame.TextRange.Font.Bold = $bold
    $shape.TextFrame.TextRange.ParagraphFormat.Alignment = $paragraphAlignment
    Set-LineInvisible $shape
    $shape.Fill.Visible = 0
    return $shape
}

function Add-Card {
    param(
        $slide,
        [double]$left,
        [double]$top,
        [double]$width,
        [double]$height,
        [int]$fillColor,
        [int]$lineColor,
        [double]$lineWeight = 1.0,
        [int]$shapeType = 5
    )

    $shape = $slide.Shapes.AddShape($shapeType, $left, $top, $width, $height)
    Set-FillSolid $shape $fillColor
    $shape.Line.Visible = -1
    $shape.Line.ForeColor.RGB = $lineColor
    $shape.Line.Weight = $lineWeight
    return $shape
}

function Add-AccentHeader {
    param(
        $slide,
        [string]$title,
        [string]$label = 'IT BOOK'
    )

    $labelShape = Add-Card -slide $slide -left (Inch 0.6) -top (Inch 0.35) -width (Inch 1.55) -height (Inch 0.35) -fillColor $script:DarkPurple -lineColor $script:DarkPurple
    $null = Add-TextBox -slide $slide -text $label -left (Inch 0.67) -top (Inch 0.39) -width (Inch 1.4) -height (Inch 0.25) -fontSize 10 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text $title -left (Inch 0.6) -top (Inch 0.76) -width (Inch 11.6) -height (Inch 0.72) -fontSize 22 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    $line = $slide.Shapes.AddShape(1, (Inch 0.6), (Inch 1.24), (Inch 12.1), 2)
    Set-FillSolid $line $script:Accent
    Set-LineInvisible $line
}

function Add-FitImage {
    param(
        $slide,
        [string]$path,
        [double]$left,
        [double]$top,
        [double]$maxWidth,
        [double]$maxHeight
    )

    $img = [System.Drawing.Image]::FromFile($path)
    try {
        $ratio = [Math]::Min($maxWidth / $img.Width, $maxHeight / $img.Height)
        $targetWidth = [double]($img.Width * $ratio)
        $targetHeight = [double]($img.Height * $ratio)
        $targetLeft = [double]($left + (($maxWidth - $targetWidth) / 2))
        $targetTop = [double]($top + (($maxHeight - $targetHeight) / 2))
    } finally {
        $img.Dispose()
    }

    return $slide.Shapes.AddPicture($path, 0, -1, $targetLeft, $targetTop, $targetWidth, $targetHeight)
}

function Ensure-LightDiagram {
    param(
        [string]$inputPath,
        [string]$outputPath
    )

    if ((Test-Path $outputPath) -and ((Get-Item $outputPath).LastWriteTime -ge (Get-Item $inputPath).LastWriteTime)) {
        return $outputPath
    }

    $bitmap = [System.Drawing.Bitmap]::new($inputPath)
    try {
        $outBitmap = [System.Drawing.Bitmap]::new($bitmap.Width, $bitmap.Height)
        try {
            for ($x = 0; $x -lt $bitmap.Width; $x++) {
                for ($y = 0; $y -lt $bitmap.Height; $y++) {
                    $pixel = $bitmap.GetPixel($x, $y)
                    $r = [Math]::Min(255, (255 - $pixel.R) + 18)
                    $g = [Math]::Min(255, (255 - $pixel.G) + 18)
                    $b = [Math]::Min(255, (255 - $pixel.B) + 18)
                    $outBitmap.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($pixel.A, $r, $g, $b))
                }
            }
            $outBitmap.Save($outputPath, [System.Drawing.Imaging.ImageFormat]::Png)
        }
        finally {
            $outBitmap.Dispose()
        }
    }
    finally {
        $bitmap.Dispose()
    }

    return $outputPath
}

function Add-StageBackground {
    param(
        $slide,
        [int]$mainColor = 0
    )

    $bg = $slide.Shapes.AddShape(1, 0, 0, $script:SlideWidth, $script:SlideHeight)
    if ($mainColor -eq 0) {
        $mainColor = $script:Canvas
    }
    Set-FillSolid $bg $mainColor
    Set-LineInvisible $bg
    $bg.Tags.Add('role', 'background') | Out-Null

    $circle1 = $slide.Shapes.AddShape(9, ($script:SlideWidth - (Inch 2.9)), (-(Inch 0.65)), (Inch 2.6), (Inch 2.6))
    Set-FillSolid $circle1 $script:Lavender
    $circle1.Fill.Transparency = 0.23
    Set-LineInvisible $circle1
    $circle1.Tags.Add('role', 'background') | Out-Null

    $circle2 = $slide.Shapes.AddShape(9, (-(Inch 0.8)), ($script:SlideHeight - (Inch 1.35)), (Inch 2.1), (Inch 2.1))
    Set-FillSolid $circle2 $script:Lavender
    $circle2.Fill.Transparency = 0.38
    Set-LineInvisible $circle2
    $circle2.Tags.Add('role', 'background') | Out-Null
}

function Resize-SlideContent {
    param(
        $slide,
        [double]$scale = 0.86
    )

    $contentShapes = @()
    for ($shapeIndex = 1; $shapeIndex -le $slide.Shapes.Count; $shapeIndex++) {
        $shape = $slide.Shapes.Item($shapeIndex)
        $isBackground = $false
        try {
            if ($shape.Tags.Item('role') -eq 'background') {
                $isBackground = $true
            }
        } catch {
        }

        if (-not $isBackground) {
            $contentShapes += $shape
        }
    }

    if ($contentShapes.Count -eq 0) {
        return
    }

    $minLeft = ($contentShapes | Measure-Object -Property Left -Minimum).Minimum
    $minTop = ($contentShapes | Measure-Object -Property Top -Minimum).Minimum
    $maxRight = ($contentShapes | ForEach-Object { $_.Left + $_.Width } | Measure-Object -Maximum).Maximum
    $maxBottom = ($contentShapes | ForEach-Object { $_.Top + $_.Height } | Measure-Object -Maximum).Maximum

    $contentWidth = $maxRight - $minLeft
    $contentHeight = $maxBottom - $minTop
    if ($contentWidth -le 0 -or $contentHeight -le 0) {
        return
    }

    $targetWidth = $contentWidth * $scale
    $targetHeight = $contentHeight * $scale
    $targetLeft = ($script:SlideWidth - $targetWidth) / 2
    $targetTop = ($script:SlideHeight - $targetHeight) / 2

    foreach ($shape in $contentShapes) {
        $oldLeft = [double]$shape.Left
        $oldTop = [double]$shape.Top
        $oldWidth = [double]$shape.Width
        $oldHeight = [double]$shape.Height

        $shape.Left = $targetLeft + (($oldLeft - $minLeft) * $scale)
        $shape.Top = $targetTop + (($oldTop - $minTop) * $scale)
        $shape.Width = $oldWidth * $scale
        $shape.Height = $oldHeight * $scale

        try {
            if ($shape.HasTextFrame -eq -1 -and $shape.TextFrame.HasText -eq -1) {
                $currentSize = [double]$shape.TextFrame.TextRange.Font.Size
                if ($currentSize -gt 0) {
                    $shape.TextFrame.TextRange.Font.Size = [Math]::Max(8, ($currentSize * $scale))
                }
            }
        } catch {
        }

        try {
            if ($shape.Line.Visible -eq -1 -and $shape.Line.Weight -gt 0) {
                $shape.Line.Weight = [Math]::Max(0.75, ($shape.Line.Weight * $scale))
            }
        } catch {
        }
    }
}

function Add-BulletText {
    param(
        $slide,
        [string[]]$items,
        [double]$left,
        [double]$top,
        [double]$width,
        [double]$height,
        [int]$fontSize = 16,
        [int]$fontColor
    )

    $text = ($items | ForEach-Object { "• $_" }) -join "`r`n"
    $null = Add-TextBox -slide $slide -text $text -left $left -top $top -width $width -height $height -fontSize $fontSize -fontColor $fontColor
}

function Add-MetricCard {
    param(
        $slide,
        [double]$left,
        [double]$top,
        [double]$width,
        [double]$height,
        [string]$value,
        [string]$caption
    )

    $null = Add-Card -slide $slide -left $left -top $top -width $width -height $height -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $accent = $slide.Shapes.AddShape(1, $left, $top, $width, 5)
    Set-FillSolid $accent $script:Accent
    Set-LineInvisible $accent
    $null = Add-TextBox -slide $slide -text $value -left ($left + 10) -top ($top + 16) -width ($width - 20) -height 34 -fontSize 24 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text $caption -left ($left + 10) -top ($top + 54) -width ($width - 20) -height 40 -fontSize 13 -fontColor $script:Body
}

function Add-Connector {
    param(
        $slide,
        [double]$x1,
        [double]$y1,
        [double]$x2,
        [double]$y2,
        [int]$color = 0,
        [double]$weight = 1.2
    )

    if ($color -eq 0) {
        $color = $script:Accent
    }
    $line = $slide.Shapes.AddLine($x1, $y1, $x2, $y2)
    $line.Line.ForeColor.RGB = $color
    $line.Line.Weight = $weight
}

$script:DarkPurple = OleColor 44 19 87
$script:Accent = OleColor 110 53 244
$script:Lavender = OleColor 234 223 255
$script:LavenderBorder = OleColor 205 186 245
$script:White = OleColor 255 255 255
$script:Canvas = OleColor 249 247 255
$script:Body = OleColor 73 57 104
$script:Muted = OleColor 118 103 149
$script:Success = OleColor 44 138 92
$script:Warm = OleColor 255 241 206

$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$projectDir = Join-Path $root 'project'
$screensDir = Join-Path $projectDir 'screenshots'
$diagramsDir = Join-Path $projectDir 'diagrams'
$outPptx = Join-Path $root 'IT_BOOK_Презентация_диплом.pptx'
$outPdf = Join-Path $root 'IT_BOOK_Презентация_диплом.pdf'
$fallbackPptx = Join-Path $root 'IT_BOOK_Презентация_диплом_компакт.pptx'
$fallbackPdf = Join-Path $root 'IT_BOOK_Презентация_диплом_компакт.pdf'
$lightSequenceDiagram = Join-Path $diagramsDir 'component-interaction-light.png'

$ppt = $null
$presentation = $null

try {
    $ppt = New-Object -ComObject PowerPoint.Application
    $ppt.Visible = -1
    $presentation = $ppt.Presentations.Add()
    $presentation.PageSetup.SlideWidth = (Inch 13.3333)
    $presentation.PageSetup.SlideHeight = (Inch 7.5)
    $null = Ensure-LightDiagram -inputPath (Join-Path $diagramsDir 'component-interaction.png') -outputPath $lightSequenceDiagram

    $script:SlideWidth = [double]$presentation.PageSetup.SlideWidth
    $script:SlideHeight = [double]$presentation.PageSetup.SlideHeight

    while ($presentation.Slides.Count -gt 0) {
        $presentation.Slides.Item(1).Delete()
    }

    $slide = $presentation.Slides.Add(1, 12)
    Add-StageBackground $slide
    $hero = Add-Card -slide $slide -left (Inch 0.7) -top (Inch 0.65) -width (Inch 8.3) -height (Inch 5.7) -fillColor $script:DarkPurple -lineColor $script:DarkPurple
    $hero.Fill.ForeColor.RGB = $script:DarkPurple
    $hero.Fill.BackColor.RGB = $script:Accent
    $hero.Fill.TwoColorGradient(1, 1)
    $null = Add-TextBox -slide $slide -text 'ДИПЛОМНЫЙ ПРОЕКТ' -left (Inch 1.0) -top (Inch 1.0) -width (Inch 2.8) -height (Inch 0.3) -fontSize 12 -fontColor $script:Lavender -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text 'Разработка образовательной веб-платформы IT BOOK' -left (Inch 1.0) -top (Inch 1.45) -width (Inch 6.3) -height (Inch 1.1) -fontSize 28 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text 'Платформа для изучения программирования, публикации материалов и взаимодействия пользователей в единой информационной среде.' -left (Inch 1.0) -top (Inch 2.55) -width (Inch 5.9) -height (Inch 0.9) -fontSize 16 -fontColor $script:Lavender

    $pill1 = Add-Card -slide $slide -left (Inch 1.0) -top (Inch 3.65) -width (Inch 1.8) -height (Inch 0.42) -fillColor (OleColor 90 48 175) -lineColor (OleColor 140 108 220)
    $pill2 = Add-Card -slide $slide -left (Inch 3.0) -top (Inch 3.65) -width (Inch 2.05) -height (Inch 0.42) -fillColor (OleColor 90 48 175) -lineColor (OleColor 140 108 220)
    $pill3 = Add-Card -slide $slide -left (Inch 5.25) -top (Inch 3.65) -width (Inch 1.55) -height (Inch 0.42) -fillColor (OleColor 90 48 175) -lineColor (OleColor 140 108 220)
    $null = Add-TextBox -slide $slide -text 'Java + Spring' -left (Inch 1.2) -top (Inch 3.72) -width (Inch 1.45) -height (Inch 0.2) -fontSize 11 -fontColor $script:White
    $null = Add-TextBox -slide $slide -text 'JWT + REST API' -left (Inch 3.2) -top (Inch 3.72) -width (Inch 1.65) -height (Inch 0.2) -fontSize 11 -fontColor $script:White
    $null = Add-TextBox -slide $slide -text 'Docker' -left (Inch 5.65) -top (Inch 3.72) -width (Inch 0.85) -height (Inch 0.2) -fontSize 11 -fontColor $script:White

    $infoCard = Add-Card -slide $slide -left (Inch 9.35) -top (Inch 1.05) -width (Inch 3.1) -height (Inch 4.8) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-TextBox -slide $slide -text 'Сведения о проекте' -left (Inch 9.6) -top (Inch 1.25) -width (Inch 2.6) -height (Inch 0.3) -fontSize 18 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text "Специальность:`r`n09.02.07 Информационные системы и программирование`r`n`r`nОбучающийся:`r`nТихонов Дмитрий Андреевич`r`n`r`nРуководитель:`r`nФудулей М. С.`r`n`r`nРостов-на-Дону, 2026" -left (Inch 9.55) -top (Inch 1.7) -width (Inch 2.6) -height (Inch 3.7) -fontSize 14 -fontColor $script:Body

    $slide = $presentation.Slides.Add(2, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Цель проекта и актуальность'
    $null = Add-Card -slide $slide -left (Inch 0.75) -top (Inch 1.55) -width (Inch 5.95) -height (Inch 4.8) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-Card -slide $slide -left (Inch 6.95) -top (Inch 1.55) -width (Inch 5.6) -height (Inch 4.8) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-TextBox -slide $slide -text 'Цель' -left (Inch 1.0) -top (Inch 1.8) -width (Inch 1.2) -height (Inch 0.3) -fontSize 20 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    $null = Add-TextBox -slide $slide -text 'Создать образовательную веб-платформу IT BOOK, которая объединяет учебные материалы по программированию, публикацию собственного контента и ключевые пользовательские сценарии в единой системе.' -left (Inch 1.0) -top (Inch 2.12) -width (Inch 5.35) -height (Inch 1.3) -fontSize 15 -fontColor $script:Body
    $null = Add-TextBox -slide $slide -text 'Основные задачи' -left (Inch 1.0) -top (Inch 3.52) -width (Inch 2.2) -height (Inch 0.3) -fontSize 15 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'спроектировать структуру и требования к системе',
        'реализовать backend на Java и Spring Boot',
        'создать web-интерфейс и защиту API',
        'добавить курсы, статьи, профиль и социальные функции'
    ) -left (Inch 1.0) -top (Inch 4.05) -width (Inch 5.0) -height (Inch 1.55) -fontSize 12 -fontColor $script:Body
    $null = Add-TextBox -slide $slide -text 'Актуальность' -left (Inch 7.2) -top (Inch 1.8) -width (Inch 2.6) -height (Inch 0.35) -fontSize 20 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'растёт интерес к самостоятельному изучению программирования',
        'пользователям нужны структурированные материалы и удобная навигация',
        'образовательные сервисы всё чаще дополняются социальными функциями',
        'клиент-серверная архитектура, REST API и JWT остаются актуальными технологиями'
    ) -left (Inch 7.2) -top (Inch 2.18) -width (Inch 4.9) -height (Inch 2.55) -fontSize 13.5 -fontColor $script:Body
    $highlight = Add-Card -slide $slide -left (Inch 7.15) -top (Inch 5.1) -width (Inch 4.75) -height (Inch 0.95) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'IT BOOK сочетает учебный контент, личный кабинет и пользовательское взаимодействие в одном продукте.' -left (Inch 7.35) -top (Inch 5.28) -width (Inch 4.3) -height (Inch 0.5) -fontSize 14 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1

    $slide = $presentation.Slides.Add(3, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Используемые технологии: Backend'
    $backendCards = @(
        @{ Title = 'Java 17'; Text = 'Основной язык серверной части. Подходит для надёжных корпоративных приложений и легко масштабируется.' },
        @{ Title = 'Spring Boot 3.2'; Text = 'Ускоряет разработку REST API, снижает объём конфигурации и удобно интегрируется с другими модулями Spring.' },
        @{ Title = 'Spring Security + JWT'; Text = 'Обеспечивает аутентификацию, разграничение прав доступа и защиту запросов к /api/*.' },
        @{ Title = 'Spring Data JPA'; Text = 'Реализует слой доступа к данным через репозитории и упрощает работу с сущностями.' },
        @{ Title = 'H2 + Flyway'; Text = 'Локальная база данных и контролируемые миграции схемы ускоряют разработку и сопровождение.' },
        @{ Title = 'Swagger / Docker'; Text = 'OpenAPI-документация упрощает проверку API, Docker обеспечивает воспроизводимый запуск.' }
    )
    $cardPositions = @(
        @((Inch 0.8), (Inch 1.55)),
        @((Inch 4.55), (Inch 1.55)),
        @((Inch 8.3), (Inch 1.55)),
        @((Inch 0.8), (Inch 4.0)),
        @((Inch 4.55), (Inch 4.0)),
        @((Inch 8.3), (Inch 4.0))
    )
    for ($i = 0; $i -lt $backendCards.Count; $i++) {
        $pos = $cardPositions[$i]
        $null = Add-Card -slide $slide -left $pos[0] -top $pos[1] -width (Inch 3.45) -height (Inch 1.95) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.1
        $accentBar = $slide.Shapes.AddShape(1, $pos[0], $pos[1], (Inch 3.45), 4)
        Set-FillSolid $accentBar $script:Accent
        Set-LineInvisible $accentBar
        $null = Add-TextBox -slide $slide -text $backendCards[$i].Title -left ($pos[0] + 10) -top ($pos[1] + 12) -width (Inch 3.1) -height (Inch 0.3) -fontSize 17 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
        $null = Add-TextBox -slide $slide -text $backendCards[$i].Text -left ($pos[0] + 10) -top ($pos[1] + 40) -width (Inch 3.1) -height (Inch 1.25) -fontSize 13 -fontColor $script:Body
    }

    $slide = $presentation.Slides.Add(4, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Используемые технологии: Frontend и инфраструктура'
    $frontendCards = @(
        @{ Title = 'HTML + CSS + JavaScript'; Text = 'Статические страницы и клиентская логика формируют понятный и быстрый пользовательский интерфейс.' },
        @{ Title = 'Dynamic UI'; Text = 'Данные о курсах, статьях и профиле подгружаются через REST API без дублирования логики на сервере.' },
        @{ Title = 'localStorage'; Text = 'Токен и часть пользовательских данных сохраняются на клиенте для работы защищённых сценариев.' },
        @{ Title = 'Course Reader'; Text = 'Отдельный режим чтения главы со страницами, навигацией и счётчиком прогресса внутри курса.' },
        @{ Title = 'Scripts и Postman'; Text = 'Подготовленные скрипты и коллекции запросов упрощают тестирование и демонстрацию API.' },
        @{ Title = 'Модульная структура'; Text = 'Разделение на HTML, CSS, JS и backend-слои делает проект удобным для расширения.' }
    )
    for ($i = 0; $i -lt $frontendCards.Count; $i++) {
        $pos = $cardPositions[$i]
        $fill = if ($i % 2 -eq 0) { $script:Lavender } else { $script:White }
        $null = Add-Card -slide $slide -left $pos[0] -top $pos[1] -width (Inch 3.45) -height (Inch 1.95) -fillColor $fill -lineColor $script:LavenderBorder -lineWeight 1.1
        $null = Add-TextBox -slide $slide -text $frontendCards[$i].Title -left ($pos[0] + 10) -top ($pos[1] + 12) -width (Inch 3.1) -height (Inch 0.3) -fontSize 17 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
        $null = Add-TextBox -slide $slide -text $frontendCards[$i].Text -left ($pos[0] + 10) -top ($pos[1] + 42) -width (Inch 3.1) -height (Inch 1.2) -fontSize 13 -fontColor $script:Body
    }

    $slide = $presentation.Slides.Add(5, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Ключевые функции платформы'
    $featureCards = @(
        @{ Title = 'Регистрация и вход'; Text = 'JWT-аутентификация, роли пользователей и защищённый доступ к операциям.' },
        @{ Title = 'Каталог курсов'; Text = 'Темы по программированию с описанием, структурой глав и учебными страницами.' },
        @{ Title = 'Публикация материалов'; Text = 'Пользователь может добавить собственную статью по выбранной категории.' },
        @{ Title = 'Личный кабинет'; Text = 'Профиль с данными пользователя, навигацией и отображением состояния авторизации.' },
        @{ Title = 'Друзья и заявки'; Text = 'Входящие и исходящие заявки, подтверждение дружбы и отображение друзей в профиле.' },
        @{ Title = 'API и сервисы'; Text = 'Swagger UI, H2 Console, тесты и сценарии локального развёртывания для сопровождения.' }
    )
    for ($i = 0; $i -lt $featureCards.Count; $i++) {
        $pos = $cardPositions[$i]
        $null = Add-Card -slide $slide -left $pos[0] -top $pos[1] -width (Inch 3.45) -height (Inch 1.95) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.1
        $icon = $slide.Shapes.AddShape(9, $pos[0] + 12, $pos[1] + 14, 24, 24)
        Set-FillSolid $icon $script:Accent
        Set-LineInvisible $icon
        $null = Add-TextBox -slide $slide -text $featureCards[$i].Title -left ($pos[0] + 44) -top ($pos[1] + 12) -width (Inch 2.8) -height (Inch 0.3) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
        $null = Add-TextBox -slide $slide -text $featureCards[$i].Text -left ($pos[0] + 12) -top ($pos[1] + 48) -width (Inch 3.05) -height (Inch 1.05) -fontSize 13 -fontColor $script:Body
    }

    $slide = $presentation.Slides.Add(6, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Архитектура приложения'
    $null = Add-Card -slide $slide -left (Inch 0.65) -top (Inch 1.5) -width (Inch 7.0) -height (Inch 5.4) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-FitImage -slide $slide -path (Join-Path $diagramsDir 'architecture-overview.png') -left (Inch 0.8) -top (Inch 1.65) -maxWidth (Inch 6.7) -maxHeight (Inch 5.05)
    $null = Add-Card -slide $slide -left (Inch 7.9) -top (Inch 1.5) -width (Inch 4.7) -height (Inch 5.4) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-TextBox -slide $slide -text 'Что показывает схема' -left (Inch 8.15) -top (Inch 1.8) -width (Inch 3.1) -height (Inch 0.3) -fontSize 19 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'frontend раздаётся как статические ресурсы внутри Spring Boot',
        'основная бизнес-логика сосредоточена в сервисном слое',
        'безопасность реализована через Spring Security и JWT-фильтр',
        'репозитории JPA работают с H2-базой данных',
        'Swagger и миграции упрощают сопровождение и проверку системы'
    ) -left (Inch 8.15) -top (Inch 2.2) -width (Inch 4.0) -height (Inch 2.9) -fontSize 15 -fontColor $script:Body
    $note = Add-Card -slide $slide -left (Inch 8.15) -top (Inch 5.45) -width (Inch 3.95) -height (Inch 0.92) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Архитектура поддерживает дальнейшее расширение: комментарии, прогресс обучения, рекомендации.' -left (Inch 8.35) -top (Inch 5.66) -width (Inch 3.55) -height (Inch 0.45) -fontSize 13 -fontColor $script:DarkPurple

    $slide = $presentation.Slides.Add(7, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Диаграмма взаимодействия компонентов'
    $null = Add-Card -slide $slide -left (Inch 0.65) -top (Inch 1.45) -width (Inch 8.25) -height (Inch 5.55) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-FitImage -slide $slide -path $lightSequenceDiagram -left (Inch 0.8) -top (Inch 1.6) -maxWidth (Inch 7.95) -maxHeight (Inch 5.25)
    $null = Add-Card -slide $slide -left (Inch 9.05) -top (Inch 1.45) -width (Inch 3.5) -height (Inch 5.55) -fillColor $script:White -lineColor $script:LavenderBorder -lineWeight 1.2
    $null = Add-TextBox -slide $slide -text 'Сценарий работы' -left (Inch 9.3) -top (Inch 1.75) -width (Inch 2.6) -height (Inch 0.4) -fontSize 19 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'пользователь открывает интерфейс и получает HTML, CSS и JS',
        'после входа отправляется POST /api/auth/login',
        'сервис аутентификации формирует JWT и роль пользователя',
        'защищённые запросы к /api/* проходят через JWT-фильтр',
        'сервисный слой обращается к репозиториям и получает данные из БД',
        'в ответ браузер обновляет интерфейс актуальными данными'
    ) -left (Inch 9.3) -top (Inch 2.28) -width (Inch 2.95) -height (Inch 4.3) -fontSize 13 -fontColor $script:Body

    $slide = $presentation.Slides.Add(8, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Ключевые сущности и модель данных'
    $null = Add-Card -slide $slide -left (Inch 0.6) -top (Inch 2.15) -width (Inch 2.55) -height (Inch 1.0) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 4.0) -top (Inch 1.7) -width (Inch 2.75) -height (Inch 1.0) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 4.0) -top (Inch 3.8) -width (Inch 2.75) -height (Inch 1.0) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 7.4) -top (Inch 1.7) -width (Inch 2.9) -height (Inch 1.0) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 7.4) -top (Inch 3.8) -width (Inch 2.9) -height (Inch 1.0) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 10.7) -top (Inch 2.75) -width (Inch 1.9) -height (Inch 0.95) -fillColor $script:Warm -lineColor (OleColor 230 198 126)
    Add-Connector -slide $slide -x1 (Inch 3.15) -y1 (Inch 2.65) -x2 (Inch 4.0) -y2 (Inch 2.2)
    Add-Connector -slide $slide -x1 (Inch 3.15) -y1 (Inch 2.65) -x2 (Inch 7.4) -y2 (Inch 2.18)
    Add-Connector -slide $slide -x1 (Inch 3.15) -y1 (Inch 2.65) -x2 (Inch 7.4) -y2 (Inch 4.3)
    Add-Connector -slide $slide -x1 (Inch 5.38) -y1 (Inch 2.7) -x2 (Inch 5.38) -y2 (Inch 3.8)
    Add-Connector -slide $slide -x1 (Inch 10.3) -y1 (Inch 4.28) -x2 (Inch 10.7) -y2 (Inch 3.22)
    $null = Add-TextBox -slide $slide -text 'Пользователь' -left (Inch 0.9) -top (Inch 2.42) -width (Inch 1.95) -height (Inch 0.24) -fontSize 15 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'аккаунт, роль, профиль' -left (Inch 0.8) -top (Inch 2.72) -width (Inch 2.12) -height (Inch 0.18) -fontSize 11.5 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Курс' -left (Inch 5.02) -top (Inch 1.97) -width (Inch 0.7) -height (Inch 0.22) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'название, категория, программа' -left (Inch 4.2) -top (Inch 2.28) -width (Inch 2.32) -height (Inch 0.22) -fontSize 10.8 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Главы курса' -left (Inch 4.58) -top (Inch 4.07) -width (Inch 1.5) -height (Inch 0.22) -fontSize 15 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'структура, страницы, контент' -left (Inch 4.15) -top (Inch 4.38) -width (Inch 2.42) -height (Inch 0.22) -fontSize 10.8 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Статья' -left (Inch 8.18) -top (Inch 1.97) -width (Inch 1.22) -height (Inch 0.22) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'автор, тема, модерация' -left (Inch 7.72) -top (Inch 2.28) -width (Inch 2.22) -height (Inch 0.22) -fontSize 10.8 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Дружба' -left (Inch 8.26) -top (Inch 4.07) -width (Inch 1.16) -height (Inch 0.22) -fontSize 15 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'заявки, статусы, связи' -left (Inch 7.68) -top (Inch 4.38) -width (Inch 2.24) -height (Inch 0.22) -fontSize 10.8 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Отзывы' -left (Inch 11.02) -top (Inch 2.98) -width (Inch 1.0) -height (Inch 0.22) -fontSize 15 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'оценка курса' -left (Inch 10.95) -top (Inch 3.28) -width (Inch 1.12) -height (Inch 0.18) -fontSize 10.8 -fontColor $script:Body -paragraphAlignment 2
    $null = Add-Card -slide $slide -left (Inch 0.8) -top (Inch 5.35) -width (Inch 11.45) -height (Inch 0.95) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Модель данных поддерживает и учебную логику, и социальное взаимодействие: пользователь изучает курсы, публикует материалы и общается с другими участниками.' -left (Inch 1.05) -top (Inch 5.6) -width (Inch 10.95) -height (Inch 0.35) -fontSize 13.5 -fontColor $script:Body

    $slide = $presentation.Slides.Add(9, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Безопасность и API'
    $null = Add-Card -slide $slide -left (Inch 0.75) -top (Inch 1.55) -width (Inch 6.15) -height (Inch 5.2) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Безопасность' -left (Inch 1.0) -top (Inch 1.85) -width (Inch 2.6) -height (Inch 0.35) -fontSize 19 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'JWT-аутентификация после регистрации и входа',
        'Spring Security фильтрует доступ к защищённым операциям',
        'роли пользователей: admin, teacher, student',
        'валидируются входные данные и критичные сущности',
        'пароли хранятся в зашифрованном виде',
        'ошибки централизованно обрабатываются на сервере'
    ) -left (Inch 1.0) -top (Inch 2.28) -width (Inch 5.45) -height (Inch 2.9) -fontSize 13.5 -fontColor $script:Body
    $flow = Add-Card -slide $slide -left (Inch 1.0) -top (Inch 5.25) -width (Inch 5.2) -height (Inch 0.95) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Поток запроса: Browser -> Controller -> JWT Filter -> Service -> Repository -> H2' -left (Inch 1.22) -top (Inch 5.5) -width (Inch 4.8) -height (Inch 0.3) -fontSize 12.5 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1

    $null = Add-Card -slide $slide -left (Inch 7.2) -top (Inch 1.55) -width (Inch 5.25) -height (Inch 5.2) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Ключевые endpoints' -left (Inch 7.45) -top (Inch 1.85) -width (Inch 3.2) -height (Inch 0.4) -fontSize 19 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    $endpoints = @(
        'POST /api/auth/login',
        'POST /api/auth/register',
        'GET /api/courses',
        'GET /api/course-book/courses/{courseId}/chapters',
        'GET /api/course-book/chapters/{chapterId}/pages/{pageNumber}',
        'GET /api/articles/approved',
        'POST /api/articles?authorId=...',
        'GET /api/friends/{userId}',
        'POST /api/friends/requests',
        'GET /api/friends/requests/incoming/{userId}'
    )
    Add-BulletText -slide $slide -items $endpoints -left (Inch 7.45) -top (Inch 2.32) -width (Inch 4.55) -height (Inch 3.5) -fontSize 12.5 -fontColor $script:Body
    $apiBox = Add-Card -slide $slide -left (Inch 7.45) -top (Inch 5.55) -width (Inch 4.7) -height (Inch 0.82) -fillColor $script:Warm -lineColor (OleColor 230 198 126)
    $null = Add-TextBox -slide $slide -text 'Swagger UI и H2 Console позволяют быстро демонстрировать и проверять работу системы.' -left (Inch 7.62) -top (Inch 5.78) -width (Inch 4.28) -height (Inch 0.34) -fontSize 12.5 -fontColor $script:Body

    $slide = $presentation.Slides.Add(10, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Интерфейс: главная страница и навигация'
    $null = Add-Card -slide $slide -left (Inch 0.75) -top (Inch 1.55) -width (Inch 8.0) -height (Inch 5.0) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-FitImage -slide $slide -path (Join-Path $screensDir 'main-page.png') -left (Inch 0.95) -top (Inch 1.78) -maxWidth (Inch 7.6) -maxHeight (Inch 4.55)
    $null = Add-Card -slide $slide -left (Inch 9.05) -top (Inch 1.55) -width (Inch 3.45) -height (Inch 5.0) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Особенности UI' -left (Inch 9.3) -top (Inch 1.85) -width (Inch 2.45) -height (Inch 0.38) -fontSize 19 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'яркий визуальный стиль и единая палитра',
        'быстрые переходы к курсам и материалам',
        'главная страница сразу объясняет назначение платформы',
        'элементы навигации подстраиваются под состояние пользователя'
    ) -left (Inch 9.3) -top (Inch 2.28) -width (Inch 2.82) -height (Inch 2.65) -fontSize 13.5 -fontColor $script:Body
    $null = Add-Card -slide $slide -left (Inch 9.22) -top (Inch 5.0) -width (Inch 2.95) -height (Inch 0.95) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Главная страница задаёт точку входа для обучения и поиска материалов.' -left (Inch 9.45) -top (Inch 5.18) -width (Inch 2.5) -height (Inch 0.5) -fontSize 13 -fontColor $script:DarkPurple

    $slide = $presentation.Slides.Add(11, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Интерфейс: авторизация и регистрация'
    $null = Add-Card -slide $slide -left (Inch 0.75) -top (Inch 1.55) -width (Inch 5.85) -height (Inch 5.05) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 6.8) -top (Inch 1.55) -width (Inch 5.85) -height (Inch 5.05) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-FitImage -slide $slide -path (Join-Path $screensDir 'login.png') -left (Inch 0.95) -top (Inch 1.8) -maxWidth (Inch 5.45) -maxHeight (Inch 4.55)
    $null = Add-FitImage -slide $slide -path (Join-Path $screensDir 'register.png') -left (Inch 7.0) -top (Inch 1.8) -maxWidth (Inch 5.45) -maxHeight (Inch 4.55)
    $null = Add-TextBox -slide $slide -text 'Вход' -left (Inch 2.8) -top (Inch 6.25) -width (Inch 1.0) -height (Inch 0.2) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Регистрация' -left (Inch 8.55) -top (Inch 6.25) -width (Inch 1.6) -height (Inch 0.2) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2

    $slide = $presentation.Slides.Add(12, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Интерфейс: курсы и пользовательский контент'
    $null = Add-Card -slide $slide -left (Inch 0.75) -top (Inch 1.55) -width (Inch 5.85) -height (Inch 4.6) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-Card -slide $slide -left (Inch 6.8) -top (Inch 1.55) -width (Inch 5.85) -height (Inch 4.6) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-FitImage -slide $slide -path (Join-Path $screensDir 'java-course.png') -left (Inch 0.95) -top (Inch 1.82) -maxWidth (Inch 5.45) -maxHeight (Inch 4.1)
    $null = Add-FitImage -slide $slide -path (Join-Path $screensDir 'books-page.png') -left (Inch 7.0) -top (Inch 1.82) -maxWidth (Inch 5.45) -maxHeight (Inch 4.1)
    $null = Add-Card -slide $slide -left (Inch 0.95) -top (Inch 6.25) -width (Inch 11.55) -height (Inch 0.62) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Слева показана страница курса с программой обучения, справа — форма добавления пользовательского материала по выбранной категории.' -left (Inch 1.15) -top (Inch 6.42) -width (Inch 11.1) -height (Inch 0.25) -fontSize 13 -fontColor $script:DarkPurple

    $slide = $presentation.Slides.Add(13, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Тестирование и развёртывание'
    $opsCards = @(
        @{ Title = 'Локальный запуск'; Text = 'Проект запускается через Maven: mvn spring-boot:run, сайт доступен на localhost:8080.' },
        @{ Title = 'Docker Compose'; Text = 'Контейнеризация позволяет воспроизводимо поднимать окружение для демонстрации и проверки.' },
        @{ Title = 'Swagger и H2 Console'; Text = 'Отдельные точки доступа помогают быстро тестировать API и работать с данными.' },
        @{ Title = 'Контроль качества'; Text = 'В проекте присутствуют интеграционные и сервисные тесты, а также сценарные скрипты взаимодействия.' }
    )
    $opsPos = @(
        @((Inch 0.9), (Inch 1.7)),
        @((Inch 6.85), (Inch 1.7)),
        @((Inch 0.9), (Inch 4.1)),
        @((Inch 6.85), (Inch 4.1))
    )
    for ($i = 0; $i -lt $opsCards.Count; $i++) {
        $pos = $opsPos[$i]
        $null = Add-Card -slide $slide -left $pos[0] -top $pos[1] -width (Inch 5.0) -height (Inch 1.75) -fillColor $script:White -lineColor $script:LavenderBorder
        $marker = $slide.Shapes.AddShape(9, $pos[0] + 14, $pos[1] + 18, 18, 18)
        Set-FillSolid $marker $script:Accent
        Set-LineInvisible $marker
        $null = Add-TextBox -slide $slide -text $opsCards[$i].Title -left ($pos[0] + 44) -top ($pos[1] + 14) -width (Inch 3.9) -height (Inch 0.25) -fontSize 17 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
        $null = Add-TextBox -slide $slide -text $opsCards[$i].Text -left ($pos[0] + 14) -top ($pos[1] + 48) -width (Inch 4.55) -height (Inch 0.82) -fontSize 12.5 -fontColor $script:Body
    }
    $null = Add-Card -slide $slide -left (Inch 2.4) -top (Inch 6.08) -width (Inch 8.6) -height (Inch 0.78) -fillColor $script:Warm -lineColor (OleColor 230 198 126)
    $null = Add-TextBox -slide $slide -text 'README, DEPLOYMENT и Postman-коллекция делают проект понятным для защиты и дальнейшего сопровождения.' -left (Inch 2.7) -top (Inch 6.28) -width (Inch 8.05) -height (Inch 0.34) -fontSize 12.5 -fontColor $script:Body

    $slide = $presentation.Slides.Add(14, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Mind map и развитие проекта'
    $null = Add-Card -slide $slide -left (Inch 3.15) -top (Inch 1.55) -width (Inch 6.95) -height (Inch 0.6) -fillColor $script:Lavender -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Mind map показывает текущую структуру проекта и вектор развития после защиты.' -left (Inch 3.4) -top (Inch 1.69) -width (Inch 6.45) -height (Inch 0.26) -fontSize 12.5 -fontColor $script:DarkPurple
    $center = Add-Card -slide $slide -left (Inch 5.35) -top (Inch 3.15) -width (Inch 1.95) -height (Inch 0.95) -fillColor $script:DarkPurple -lineColor $script:DarkPurple
    $null = Add-TextBox -slide $slide -text 'IT BOOK' -left (Inch 5.6) -top (Inch 3.47) -width (Inch 1.42) -height (Inch 0.24) -fontSize 21 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $branches = @(
        @{ Title = 'Пользователи'; Text = 'регистрация, роли, профиль'; Left = Inch 1.0; Top = Inch 2.2 },
        @{ Title = 'Контент'; Text = 'курсы, главы, страницы, статьи'; Left = Inch 1.0; Top = Inch 5.0 },
        @{ Title = 'Безопасность'; Text = 'JWT, валидация, защита API'; Left = Inch 10.0; Top = Inch 2.2 },
        @{ Title = 'Социальные функции'; Text = 'друзья, заявки, взаимодействие'; Left = Inch 9.6; Top = Inch 5.0 },
        @{ Title = 'Развитие'; Text = 'комментарии, прогресс, рекомендации'; Left = Inch 4.45; Top = Inch 6.0 }
    )
    foreach ($branch in $branches) {
        $null = Add-Card -slide $slide -left $branch.Left -top $branch.Top -width (Inch 2.9) -height (Inch 0.95) -fillColor $script:White -lineColor $script:LavenderBorder
        $null = Add-TextBox -slide $slide -text $branch.Title -left ($branch.Left + 10) -top ($branch.Top + 10) -width (Inch 2.6) -height (Inch 0.2) -fontSize 16 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
        $null = Add-TextBox -slide $slide -text $branch.Text -left ($branch.Left + 10) -top ($branch.Top + 34) -width (Inch 2.6) -height (Inch 0.22) -fontSize 11 -fontColor $script:Body -paragraphAlignment 2
    }
    Add-Connector -slide $slide -x1 (Inch 5.35) -y1 (Inch 3.63) -x2 (Inch 3.9) -y2 (Inch 2.68)
    Add-Connector -slide $slide -x1 (Inch 5.35) -y1 (Inch 3.72) -x2 (Inch 3.9) -y2 (Inch 5.48)
    Add-Connector -slide $slide -x1 (Inch 7.3) -y1 (Inch 3.63) -x2 (Inch 10.0) -y2 (Inch 2.68)
    Add-Connector -slide $slide -x1 (Inch 7.3) -y1 (Inch 3.72) -x2 (Inch 9.6) -y2 (Inch 5.48)
    Add-Connector -slide $slide -x1 (Inch 6.32) -y1 (Inch 4.1) -x2 (Inch 5.78) -y2 (Inch 6.0)

    $slide = $presentation.Slides.Add(15, 12)
    Add-StageBackground $slide
    Add-AccentHeader -slide $slide -title 'Экономическое обоснование и практическая значимость'
    Add-MetricCard -slide $slide -left (Inch 0.9) -top (Inch 1.75) -width (Inch 3.55) -height (Inch 1.45) -value '215 074 руб.' -caption 'общая стоимость разработки проекта'
    Add-MetricCard -slide $slide -left (Inch 4.9) -top (Inch 1.75) -width (Inch 3.55) -height (Inch 1.45) -value '29 394 руб.' -caption 'расчётная чистая прибыль разработчика'
    Add-MetricCard -slide $slide -left (Inch 8.9) -top (Inch 1.75) -width (Inch 3.55) -height (Inch 1.45) -value '6 831 руб./мес.' -caption 'стоимость владения готовым продуктом'
    $null = Add-Card -slide $slide -left (Inch 0.9) -top (Inch 3.6) -width (Inch 11.55) -height (Inch 2.55) -fillColor $script:White -lineColor $script:LavenderBorder
    $null = Add-TextBox -slide $slide -text 'Практическая ценность проекта' -left (Inch 1.15) -top (Inch 3.9) -width (Inch 4.6) -height (Inch 0.4) -fontSize 18 -fontColor $script:DarkPurple -fontName 'Segoe UI Semibold' -bold -1
    Add-BulletText -slide $slide -items @(
        'готовый программный продукт может использоваться как учебная демонстрационная система',
        'архитектура проекта подходит как основа для дальнейшего развития платформы',
        'решение показывает полный цикл создания современного клиент-серверного веб-приложения',
        'экономические показатели подтверждают целесообразность реализации проекта'
    ) -left (Inch 1.15) -top (Inch 4.42) -width (Inch 10.8) -height (Inch 1.2) -fontSize 13.3 -fontColor $script:Body

    $slide = $presentation.Slides.Add(16, 12)
    Add-StageBackground $slide
    $panel = Add-Card -slide $slide -left (Inch 1.55) -top (Inch 1.1) -width (Inch 10.3) -height (Inch 5.3) -fillColor $script:DarkPurple -lineColor $script:DarkPurple
    $panel.Fill.ForeColor.RGB = $script:DarkPurple
    $panel.Fill.BackColor.RGB = $script:Accent
    $panel.Fill.TwoColorGradient(1, 2)
    $null = Add-TextBox -slide $slide -text 'Спасибо за внимание' -left (Inch 2.4) -top (Inch 2.25) -width (Inch 8.6) -height (Inch 0.6) -fontSize 31 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Проект IT BOOK демонстрирует создание современной образовательной веб-платформы с безопасным API, учебным контентом и социальными возможностями.' -left (Inch 2.25) -top (Inch 3.08) -width (Inch 8.95) -height (Inch 0.8) -fontSize 17 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2
    $null = Add-TextBox -slide $slide -text 'Вопросы?' -left (Inch 5.35) -top (Inch 4.45) -width (Inch 2.2) -height (Inch 0.35) -fontSize 24 -fontColor $script:White -fontName 'Segoe UI Semibold' -bold -1 -paragraphAlignment 2

    try {
        if (Test-Path $outPptx) {
            Remove-Item $outPptx -Force
        }
        if (Test-Path $outPdf) {
            Remove-Item $outPdf -Force
        }
    }
    catch {
        $outPptx = $fallbackPptx
        $outPdf = $fallbackPdf
        if (Test-Path $outPptx) {
            Remove-Item $outPptx -Force
        }
        if (Test-Path $outPdf) {
            Remove-Item $outPdf -Force
        }
    }

    $presentation.SaveAs($outPptx, 24)
    $presentation.SaveAs($outPdf, 32)

    Write-Output "PPTX: $outPptx"
    Write-Output "PDF: $outPdf"
}
finally {
    if ($presentation) {
        $presentation.Close()
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($presentation) | Out-Null
    }
    if ($ppt) {
        $ppt.Quit()
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($ppt) | Out-Null
    }
    [GC]::Collect()
    [GC]::WaitForPendingFinalizers()
}











