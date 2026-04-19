package com.example.resumetailor.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class LayoutConstants {
    private final double fontSizePt;
    private final double marginTopIn;
    private final double marginBottomIn;
    private final double marginLeftIn;
    private final double marginRightIn;
    private final double itemSepPt;
    private final double topSepPt;
    private final double bulletTightenPt;

    public LayoutConstants(double fontSizePt,
                           double marginTopIn,
                           double marginBottomIn,
                           double marginLeftIn,
                           double marginRightIn,
                           double itemSepPt,
                           double topSepPt,
                           double bulletTightenPt) {
        this.fontSizePt = fontSizePt;
        this.marginTopIn = marginTopIn;
        this.marginBottomIn = marginBottomIn;
        this.marginLeftIn = marginLeftIn;
        this.marginRightIn = marginRightIn;
        this.itemSepPt = itemSepPt;
        this.topSepPt = topSepPt;
        this.bulletTightenPt = bulletTightenPt;
    }

    public double getFontSizePt() {
        return fontSizePt;
    }

    public double getMarginTopIn() {
        return marginTopIn;
    }

    public double getMarginBottomIn() {
        return marginBottomIn;
    }

    public double getMarginLeftIn() {
        return marginLeftIn;
    }

    public double getMarginRightIn() {
        return marginRightIn;
    }

    public double getItemSepPt() {
        return itemSepPt;
    }

    public double getTopSepPt() {
        return topSepPt;
    }

    public double getBulletTightenPt() {
        return bulletTightenPt;
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("fontSizePt", String.valueOf(fontSizePt));
        map.put("marginTopIn", String.valueOf(marginTopIn));
        map.put("marginBottomIn", String.valueOf(marginBottomIn));
        map.put("marginLeftIn", String.valueOf(marginLeftIn));
        map.put("marginRightIn", String.valueOf(marginRightIn));
        map.put("itemSepPt", String.valueOf(itemSepPt));
        map.put("topSepPt", String.valueOf(topSepPt));
        map.put("bulletTightenPt", String.valueOf(bulletTightenPt));
        return map;
    }
}
