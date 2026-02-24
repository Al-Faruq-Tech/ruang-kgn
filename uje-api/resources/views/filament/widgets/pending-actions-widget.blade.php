<x-filament-widgets::widget>
    <x-filament::section>
        <x-slot name="heading">
            <div class="flex items-center gap-2">
                <span>Pending Actions</span>
                @if($this->getPendingCount() > 0)
                    <span class="inline-flex items-center justify-center px-2 py-0.5 text-xs font-bold rounded-full bg-red-500/20 text-red-400">
                        {{ $this->getPendingCount() }}
                    </span>
                @endif
            </div>
        </x-slot>

        <div class="space-y-3">
            @forelse($this->getPendingBooks() as $book)
                <div class="p-3 rounded-lg bg-white/5 border border-white/5 hover:bg-white/10 transition-colors">
                    <div class="flex justify-between mb-2">
                        <span class="text-xs font-semibold text-primary uppercase">Book Submission</span>
                        <span class="text-[10px] text-gray-500">{{ $book->created_at->diffForHumans() }}</span>
                    </div>
                    <p class="text-sm text-white mb-3">
                        <span class="font-medium">"{{ Str::limit($book->title, 25) }}"</span> 
                        by {{ $book->author }}
                    </p>
                    <div class="flex gap-2">
                        <x-filament::button 
                            wire:click="approveBook({{ $book->id }})"
                            size="xs"
                            color="primary"
                            class="flex-1"
                        >
                            Approve
                        </x-filament::button>
                        <x-filament::button 
                            wire:click="rejectBook({{ $book->id }})"
                            size="xs"
                            color="gray"
                            outlined
                        >
                            Reject
                        </x-filament::button>
                    </div>
                </div>
            @empty
                <div class="p-4 text-center text-gray-500">
                    <x-heroicon-o-check-circle class="w-8 h-8 mx-auto mb-2 text-green-500"/>
                    <p class="text-sm">No pending actions</p>
                </div>
            @endforelse
        </div>
    </x-filament::section>
</x-filament-widgets::widget>
