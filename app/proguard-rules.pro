# Gson DTO кластарын рефлексия арқылы толтырады, сондықтан R8 олардың өрістерін
# өшірмеуі және атын өзгертпеуі керек.
-keep class kz.qarjyflow.data.remote.dto.** { *; }

# Room entity кластары
-keep class kz.qarjyflow.data.local.entity.** { *; }
