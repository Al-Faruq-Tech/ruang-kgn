<x-filament-panels::page>
    {{-- Welcome Banner --}}
    <div class="mb-6">
        <h2 class="text-3xl font-bold text-white tracking-tight">
            {{ $this->getGreeting() }}, {{ $this->getAdminName() }}
        </h2>
        <p class="text-gray-400 text-base mt-1">
            Here is what's happening in the UJE ecosystem today.
        </p>
    </div>

    {{-- Widgets --}}
    <x-filament-widgets::widgets
        :widgets="$this->getVisibleWidgets()"
        :columns="$this->getColumns()"
    />
</x-filament-panels::page>
