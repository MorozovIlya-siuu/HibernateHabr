package ru.habr.hibernate.example.parser.lab3;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HabrParser {
    private final HtmlLoader loader = new HtmlLoader();
    private static final String BASE_URL = "https://habr.com/ru/articles/";
    private static final Pattern DIGITS = Pattern.compile("(\\d+)");

    public List<Publication> parse() {
        try {
            return parseDocument(loader.load(BASE_URL));
        } catch (IOException e) {
            System.err.println("Ошибка парсинга: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Publication> parseDocument(Document doc) {
        List<Publication> publications = new ArrayList<>();
        Elements articles = doc.select("article.tm-articles-list__item");
        for (Element article : articles) {
            Publication pub = new Publication();

            Element titleEl = article.selectFirst("h2.article-title a, h2.tm-title a");
            if (titleEl != null) {
                pub.setTitle(titleEl.text().trim());
                pub.setUrl(titleEl.attr("abs:href"));
            }

            Element authorEl = article.selectFirst("a.tm-user-info__username");
            if (authorEl != null) pub.setAuthor(authorEl.text().trim());

            Element timeEl = article.selectFirst("time[datetime]");
            if (timeEl != null) {
                try {
                    OffsetDateTime odt = OffsetDateTime.parse(timeEl.attr("datetime"));
                    pub.setPublishedAt(odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime());
                } catch (Exception ignored) { }
            }

            Element readEl = article.selectFirst(".tm-article-reading-time__label");
            if (readEl != null) {
                Matcher m = DIGITS.matcher(readEl.text());
                if (m.find()) pub.setReadTimeMinutes(Integer.parseInt(m.group(1)));
            }

            Element viewsEl = article.selectFirst(".reach-counter .tm-icon-counter__value");
            if (viewsEl != null) pub.setViews(parseViews(viewsEl));

            Element leadEl = article.selectFirst(".lead .article-formatted-body");
            if (leadEl != null) pub.setPreviewText(leadEl.text().trim());

            Element imgEl = article.selectFirst("img.lead-image");
            if (imgEl != null) pub.setImageUrl(imgEl.attr("abs:src"));

            Elements hubs = article.select("a.tm-publication-hub__link");
            List<String> hubList = new ArrayList<>();
            for (Element hub : hubs) {
                String t = hub.text().trim();
                if (!t.isEmpty()) hubList.add(t);
            }
            pub.setHubs(hubList);

            publications.add(pub);
        }
        return publications;
    }

    private Integer parseViews(Element el) {
        String full = el.attr("title");
        if (full.matches("\\d+")) return Integer.parseInt(full);
        String text = el.text();
        Matcher m = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*([KkMm]?)").matcher(text);
        if (m.find()) {
            double v = Double.parseDouble(m.group(1).replace(',', '.'));
            String suf = m.group(2).toUpperCase();
            if (suf.equals("K")) v *= 1000;
            else if (suf.equals("M")) v *= 1_000_000;
            return (int) Math.round(v);
        }
        return null;
    }
}