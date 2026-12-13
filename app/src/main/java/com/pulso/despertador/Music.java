package com.pulso.despertador;

import android.app.Activity;
import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.stream.Collectors;

final class Music {
    static final String LOCAL = "Archivos del teléfono";

    private Music() {}

    static String detectProvider(Uri uri) {
        if ("content".equals(uri.getScheme())) return LOCAL;
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null
            || uri.getUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) return "";
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (host.equals("open.spotify.com")) {
            List<String> segments = uri.getPathSegments();
            int type = !segments.isEmpty() && segments.get(0).startsWith("intl-") ? 1 : 0;
            if (segments.size() == type + 2
                && Arrays.asList("track", "album", "playlist").contains(segments.get(type))
                && segments.get(type + 1).matches("[A-Za-z0-9]+")) return "Spotify";
        }
        if (host.equals("youtu.be") && uri.getPathSegments().size() == 1
            && uri.getPathSegments().get(0).matches("[A-Za-z0-9_-]{11}")) return "YouTube";
        boolean youtubeMusic = host.equals("music.youtube.com");
        if (youtubeMusic || Arrays.asList("youtube.com", "www.youtube.com", "m.youtube.com").contains(host)) {
            String video = uri.getQueryParameter("v");
            String playlist = uri.getQueryParameter("list");
            if (("/watch".equals(uri.getPath()) && video != null && video.matches("[A-Za-z0-9_-]{11}"))
                || ("/playlist".equals(uri.getPath()) && playlist != null
                    && playlist.matches("[A-Za-z0-9_-]+"))) return youtubeMusic ? "YouTube Music" : "YouTube";
        }
        return "";
    }

    static Preferences.Favorite pick(List<Preferences.Favorite> favorites, String provider,
                                      String mood, String recent, String suggestedId) {
        var candidates = favorites.stream().filter(item -> item.provider().equals(provider)
            && (item.mood().isEmpty() || item.mood().equals(mood))).collect(Collectors.toList());
        var matching = candidates.stream().filter(item -> item.mood().equals(mood)).collect(Collectors.toList());
        var group = matching.isEmpty() ? candidates : matching;
        for (var item : group) {
            if (item.id().equals(suggestedId) && !item.titleLine().equals(recent)) return item;
        }
        return group.stream().filter(item -> !item.titleLine().equals(recent)).findFirst()
            .orElse(group.isEmpty() ? null : group.get(0));
    }

    static boolean play(Activity activity, Preferences.Favorite song, boolean automatic, boolean morningSong) {
        if (LOCAL.equals(song.provider())) {
            if (song.uri().isEmpty()) return false;
            Intent play = new Intent(activity, LocalMusicService.class)
                .setAction(LocalMusicService.PLAY).setData(Uri.parse(song.uri()))
                .putExtra("title", song.titleLine())
                .putExtra(LocalMusicService.MORNING_SONG, morningSong);
            activity.startForegroundService(play);
            return true;
        }
        String app = switch (song.provider()) {
            case "Spotify" -> "com.spotify.music";
            case "YouTube Music" -> "com.google.android.apps.youtube.music";
            default -> "com.google.android.youtube";
        };
        Uri direct = song.uri().isEmpty() ? null : Uri.parse(song.uri());
        String query = song.title() + (song.artist().isEmpty() ? "" : " " + song.artist());
        // Video links identify the exact content and let YouTube start it when supported.
        if (direct != null && !song.provider().equals("Spotify") && open(activity, direct, app)) {
            return true;
        }
        boolean album = direct != null && direct.getPathSegments().contains("album");
        boolean playlist = direct != null && (direct.getPathSegments().contains("playlist")
            || "/playlist".equals(direct.getPath()));
        if (automatic) {
            String focus = playlist ? "vnd.android.cursor.item/playlist"
                : album ? "vnd.android.cursor.item/album" : "vnd.android.cursor.item/audio";
            Intent play = new Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
                .setPackage(app)
                .putExtra(SearchManager.QUERY, query)
                .putExtra(MediaStore.EXTRA_MEDIA_FOCUS, focus);
            if (playlist) play.putExtra(MediaStore.EXTRA_MEDIA_PLAYLIST, song.title());
            else if (album) play.putExtra(MediaStore.EXTRA_MEDIA_ALBUM, song.title());
            else play.putExtra(MediaStore.EXTRA_MEDIA_TITLE, song.title());
            if (!song.artist().isEmpty()) play.putExtra(MediaStore.EXTRA_MEDIA_ARTIST, song.artist());
            if (launch(activity, play)) return true;
        }
        if (direct != null) return open(activity, direct, app);
        Uri search = switch (song.provider()) {
            case "Spotify" -> Uri.parse("https://open.spotify.com").buildUpon()
                .appendPath("search").appendPath(query).build();
            case "YouTube Music" -> Uri.parse("https://music.youtube.com/search").buildUpon()
                .appendQueryParameter("q", query).build();
            default -> Uri.parse("https://www.youtube.com/results").buildUpon()
                .appendQueryParameter("search_query", query).build();
        };
        return open(activity, search, app);
    }

    private static boolean open(Activity activity, Uri link, String app) {
        return launch(activity, new Intent(Intent.ACTION_VIEW, link).setPackage(app))
            || launch(activity, new Intent(Intent.ACTION_VIEW, link));
    }

    private static boolean launch(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
    }
}
