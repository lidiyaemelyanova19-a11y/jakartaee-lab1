<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/">
        <html>
            <head>
                <title>Заказ-наряды — REST API</title>
                <style>
                    body { font-family: Segoe UI, Arial, sans-serif; margin: 24px; color: #1f2933; }
                    nav { margin-bottom: 18px; font-size: 14px; }
                    nav a { margin-right: 14px; color: #1d4ed8; text-decoration: none; }
                    h1 { font-size: 22px; margin: 0 0 16px; }
                    table { border-collapse: collapse; width: 100%; font-size: 14px; }
                    th, td { border: 1px solid #d7dde5; padding: 8px 10px; text-align: left; vertical-align: top; }
                    th { background: #eef2f7; }
                    tr:nth-child(even) td { background: #fafbfd; }
                    a { color: #1d4ed8; }
                    .status { font-weight: 600; }
                    .card { border: 1px solid #d7dde5; border-radius: 8px; padding: 18px; max-width: 620px; }
                    .card dt { font-weight: 600; margin-top: 10px; }
                    .card dd { margin: 2px 0 0 0; }
                </style>
            </head>
            <body>
                <nav>
                    <a href="/api/cars">Автомобили (XML)</a>
                    <a href="/api/orders">Заказ-наряды (XML)</a>
                    <a href="/api/orders?format=json">JSON</a>
                </nav>
                <xsl:apply-templates select="orders | order"/>
            </body>
        </html>
    </xsl:template>

    <!-- Корневой элемент <orders>: таблица заказ-нарядов -->
    <xsl:template match="orders">
        <h1>Заказ-наряды: <xsl:value-of select="count(order)"/></h1>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Автомобиль</th>
                    <th>Описание работ</th>
                    <th>Статус</th>
                    <th>Открыт</th>
                    <th>Закрыт</th>
                    <th>Стоимость, ₽</th>
                </tr>
            </thead>
            <tbody>
                <xsl:apply-templates select="order" mode="row"/>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="order" mode="row">
        <tr>
            <td><a href="/api/orders/{id}">#<xsl:value-of select="id"/></a></td>
            <td>
                <a href="/api/cars/{car/id}">
                    <xsl:value-of select="concat(car/brand, ' ', car/model)"/>
                    (<xsl:value-of select="car/plate"/>)
                </a>
            </td>
            <td><xsl:value-of select="description"/></td>
            <td class="status"><xsl:value-of select="status"/></td>
            <td><xsl:value-of select="openedAt"/></td>
            <td><xsl:value-of select="closedAt"/></td>
            <td><xsl:value-of select="cost"/></td>
        </tr>
    </xsl:template>

    <!-- Корневой элемент <order>: карточка одного заказ-наряда -->
    <xsl:template match="order">
        <h1>Заказ-наряд #<xsl:value-of select="id"/></h1>
        <div class="card">
            <dl>
                <dt>Автомобиль</dt>
                <dd>
                    <a href="/api/cars/{car/id}">
                        <xsl:value-of select="concat(car/brand, ' ', car/model)"/>
                        (<xsl:value-of select="car/plate"/>)
                    </a>
                </dd>
                <dt>Описание работ</dt>
                <dd><xsl:value-of select="description"/></dd>
                <dt>Статус</dt>
                <dd><xsl:value-of select="status"/></dd>
                <dt>Открыт</dt>
                <dd><xsl:value-of select="openedAt"/></dd>
                <dt>Закрыт</dt>
                <dd><xsl:value-of select="closedAt"/></dd>
                <dt>Стоимость</dt>
                <dd><xsl:value-of select="cost"/> ₽</dd>
            </dl>
            <p>
                <a href="/api/orders?carId={car/id}">Все наряды этого автомобиля</a> ·
                <a href="/api/orders">← ко всем нарядам</a>
            </p>
        </div>
    </xsl:template>

</xsl:stylesheet>
