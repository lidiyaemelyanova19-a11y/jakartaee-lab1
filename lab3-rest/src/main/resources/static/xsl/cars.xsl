<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/">
        <html>
            <head>
                <title>Автомобили — REST API</title>
                <style>
                    body { font-family: Segoe UI, Arial, sans-serif; margin: 24px; color: #1f2933; }
                    nav { margin-bottom: 18px; font-size: 14px; }
                    nav a { margin-right: 14px; color: #1d4ed8; text-decoration: none; }
                    h1 { font-size: 22px; margin: 0 0 16px; }
                    table { border-collapse: collapse; width: 100%; font-size: 14px; }
                    th, td { border: 1px solid #d7dde5; padding: 8px 10px; text-align: left; }
                    th { background: #eef2f7; }
                    tr:nth-child(even) td { background: #fafbfd; }
                    a { color: #1d4ed8; }
                    .card { border: 1px solid #d7dde5; border-radius: 8px; padding: 18px; max-width: 620px; }
                    .card dt { font-weight: 600; margin-top: 10px; }
                    .card dd { margin: 2px 0 0 0; }
                </style>
            </head>
            <body>
                <nav>
                    <a href="/api/cars">Автомобили (XML)</a>
                    <a href="/api/orders">Заказ-наряды (XML)</a>
                    <a href="/api/cars?format=json">JSON</a>
                </nav>
                <xsl:apply-templates select="cars | car"/>
            </body>
        </html>
    </xsl:template>

    <!-- Корневой элемент <cars>: таблица всех автомобилей -->
    <xsl:template match="cars">
        <h1>Автомобили: <xsl:value-of select="count(car)"/></h1>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Марка и модель</th>
                    <th>VIN</th>
                    <th>Госномер</th>
                    <th>Год</th>
                    <th>Владелец</th>
                    <th>Навигация</th>
                </tr>
            </thead>
            <tbody>
                <xsl:apply-templates select="car" mode="row"/>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="car" mode="row">
        <tr>
            <td><a href="/api/cars/{id}">#<xsl:value-of select="id"/></a></td>
            <td><xsl:value-of select="concat(brand, ' ', model)"/></td>
            <td><xsl:value-of select="vin"/></td>
            <td><xsl:value-of select="plate"/></td>
            <td><xsl:value-of select="year"/></td>
            <td><xsl:value-of select="ownerName"/></td>
            <td><a href="/api/orders?carId={id}">Заказ-наряды</a></td>
        </tr>
    </xsl:template>

    <!-- Корневой элемент <car>: карточка одного автомобиля -->
    <xsl:template match="car">
        <h1>Автомобиль #<xsl:value-of select="id"/></h1>
        <div class="card">
            <dl>
                <dt>Марка и модель</dt>
                <dd><xsl:value-of select="concat(brand, ' ', model)"/></dd>
                <dt>VIN</dt>
                <dd><xsl:value-of select="vin"/></dd>
                <dt>Госномер</dt>
                <dd><xsl:value-of select="plate"/></dd>
                <dt>Год выпуска</dt>
                <dd><xsl:value-of select="year"/></dd>
                <dt>Владелец</dt>
                <dd><xsl:value-of select="ownerName"/></dd>
            </dl>
            <p><a href="/api/orders?carId={id}">Заказ-наряды этого автомобиля</a></p>
            <p><a href="/api/cars">← ко всем автомобилям</a></p>
        </div>
    </xsl:template>

</xsl:stylesheet>
